package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.UpdateMembersRequest;
import com.project.fcm.club_service.dtos.responses.MemberUpdateItemResponse;
import com.project.fcm.club_service.dtos.requests.MemberUpdateItemRequest;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.TreasurerBankInfo;
import com.project.fcm.club_service.models.UpdateMemberItem;
import com.project.fcm.club_service.models.UpdateMembersRecord;
import com.project.fcm.club_service.models.enums.RequestStatus;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.UpdateMembersRecordRepository;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.repositories.TreasurerBankInfoRepository;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.services.UpdateMembersService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.UpdateMembersMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UpdateMembersServiceImpl implements UpdateMembersService {

    private final MemberService memberService;
    private final UpdateMembersRecordRepository recordRepository;
    private final ClubRepository clubRepository;
    private final MemberRepository memberRepository;
    private final ClubRoleRepository roleRepository;
    private final TreasurerBankInfoRepository bankInfoRepository;

    /**
     * President gửi yêu cầu update roles cho member.
     * Trả về danh sách item gửi lên để frontend hiển thị.
     */
    @Override
    @Transactional
    public List<MemberUpdateItemRequest> sendUpdateMembersRequest(UUID clubId, UpdateMembersRequest request) {
        UUID senderId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("User is not logged in"));

        // 1. Kiểm tra sender là president trong club
        if (!memberService.hasRole(senderId, clubId, "PRESIDENT")) {
            throw new AccessDeniedException("Only president can send update request");
        }

        // 2. Check danh sách roles có đủ chức
        Set<UUID> roleIds = request.getMembers().stream()
                .map(MemberUpdateItemRequest::getRoleId)
                .collect(Collectors.toSet());

        List<String> requiredRoles = Arrays.asList("PRESIDENT", "TREASURER", "VICE-PRESIDENT");
        List<String> existingRoles = roleRepository.findAllById(roleIds)
                .stream()
                .map(r -> r.getName().toUpperCase())
                .collect(Collectors.toList());

        for (String reqRole : requiredRoles) {
            if (!existingRoles.contains(reqRole)) {
                throw new IllegalArgumentException("Update request must include role: " + reqRole);
            }
        }

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found!"));

        // Lấy tất cả memberId từ request
        Set<UUID> memberIds = request.getMembers().stream()
                .map(MemberUpdateItemRequest::getMemberId)
                .collect(Collectors.toSet());

        // Query tất cả member 1 lần
        Map<UUID, Member> memberMap = memberRepository.findAllById(memberIds)
                .stream()
                .collect(Collectors.toMap(Member::getId, m -> m));

        // 3. Tạo entity UpdateMembersRecord + items
        UpdateMembersRecord record = new UpdateMembersRecord();
        record.setClub(club);
        record.setSenderId(senderId);
        record.setStatus(RequestStatus.PENDING);

        List<UpdateMemberItem> items = request.getMembers().stream()
                .map(m -> {
                    Member memberEntity = memberMap.get(m.getMemberId());
                    if (memberEntity == null) {
                        throw new RuntimeException("Member not found: " + m.getMemberId());
                    }

                    UpdateMemberItem item = new UpdateMemberItem();
                    item.setMember(memberEntity);
                    item.setRole(roleRepository.findById(m.getRoleId())
                            .orElseThrow(() -> new RuntimeException("Role not found!")));
                    item.setRequest(record);
                    return item;
                })
                .collect(Collectors.toList());

        record.setItems(items);

        // 3. Tạo entity UpdateMembersRecord + items
        // UpdateMembersRecord record = UpdateMembersMapper.toRecord(club, senderId,
        // request);
        record.setStatus(RequestStatus.PENDING);
        recordRepository.save(record);

        // 4. Trả về DTO để frontend hiển thị
        return UpdateMembersMapper.toResponseList(record);
    }

    /**
     * Admin approve yêu cầu update member roles.
     * Trả về danh sách member sau khi cập nhật role.
     */
    @Override
    @Transactional
    public List<MemberUpdateItemResponse> approveUpdateMembersRequest(UUID requestId) {

        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can approve requests");
        }

        UpdateMembersRecord record = recordRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Request not found"));

        if (record.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("Request already processed");
        }

        UUID clubId = record.getClub().getId();

        // Lấy tất cả member hiện tại trong club
        List<Member> currentMembers = memberRepository.findByClubId(clubId);

        // Convert request items → Map(memberId → newRoleId)
        Map<UUID, UUID> requestRoleMap = record.getItems().stream()
                .collect(Collectors.toMap(
                        i -> i.getMember().getId(),
                        i -> i.getRole().getId()));

        // Lấy role MEMBER ID để downgrade
        UUID memberRoleId = roleRepository.findByNameIgnoreCase("MEMBER")
                .orElseThrow(() -> new RuntimeException("MEMBER role not found"))
                .getId();

        List<MemberUpdateItemResponse> results = new ArrayList<>();

        for (Member member : currentMembers) {

            UUID oldRoleId = member.getClubRole().getId();
            UUID newRoleId = requestRoleMap.get(member.getId());
            if (newRoleId != null) {
                // CASE 1: Nằm trong request → UPDATE role

                if (!oldRoleId.equals(newRoleId)) {
                    memberService.updateMemberRole(member.getId(), newRoleId);

                    // ========= BỔ SUNG: HANDLE TREASURER =========
                    ClubRole newRole = roleRepository.findById(newRoleId)
                            .orElseThrow(() -> new NoSuchElementException("ClubRole not found"));

                    if (newRole.getName().equalsIgnoreCase("treasurer")) {

                        TreasurerBankInfo bankInfo = bankInfoRepository.findByTreasurer(member)
                                .orElseGet(() -> {
                                    TreasurerBankInfo info = new TreasurerBankInfo();
                                    info.setTreasurer(member);
                                    return info;
                                });

                        bankInfoRepository.save(bankInfo);
                    }
                    // ========= END TREASURER LOGIC ===============
                    results.add(MemberUpdateItemResponse.builder()
                            .memberId(member.getId())
                            .oldRoleId(oldRoleId)
                            .newRoleId(newRoleId)
                            .action("UPDATE")
                            .build());
                } else {
                    // CASE 2: Role giữ nguyên → KEEP (trừ MEMBER)
                    if (!oldRoleId.equals(memberRoleId)) {
                        results.add(MemberUpdateItemResponse.builder()
                                .memberId(member.getId())
                                .oldRoleId(oldRoleId)
                                .newRoleId(oldRoleId)
                                .action("KEEP")
                                .build());
                    }
                }

            } else {
                // CASE 3: Không có trong request → DOWNGRADE về MEMBER
                if (!oldRoleId.equals(memberRoleId)) {
                    memberService.updateMemberRole(member.getId(), memberRoleId);

                    results.add(MemberUpdateItemResponse.builder()
                            .memberId(member.getId())
                            .oldRoleId(oldRoleId)
                            .newRoleId(memberRoleId)
                            .action("DOWNGRADE")
                            .build());
                }
                // CASE 4: đang MEMBER và giữ nguyên → KHÔNG GHI
            }
        }

        // Đổi trạng thái request
        record.setStatus(RequestStatus.APPROVED);
        recordRepository.save(record);

        return results;
    }

    /**
     * Admin reject yêu cầu update member roles.
     */
    @Override
    @Transactional
    public String rejectUpdateMembersRequest(UUID requestId) {
        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can reject requests");
        }

        UpdateMembersRecord record = recordRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("UpdateMembersRequest not found: " + requestId));

        if (record.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("Request is already processed: " + record.getStatus());
        }

        record.setStatus(RequestStatus.REJECTED);
        recordRepository.save(record);
        return "Request rejected successfully";
    }

    @Override
    public List<UpdateMembersRecord> getRequestsByClub(UUID clubId, RequestStatus status) {
        if (status != null) {
            return recordRepository.findByClubIdAndStatus(clubId, status);
        } else {
            return recordRepository.findByClubId(clubId);
        }
    }

    @Override
    public List<UpdateMembersRecord> getRequestsBySender(UUID senderId) {
        return recordRepository.findBySenderId(senderId);
    }
}