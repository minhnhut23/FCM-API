package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.UpdateMembersRequest;
import com.project.fcm.club_service.dtos.requests.MemberUpdateItemRequest;
import com.project.fcm.club_service.models.UpdateMemberItem;
import com.project.fcm.club_service.models.UpdateMembersRecord;
import com.project.fcm.club_service.models.enums.RequestStatus;
import com.project.fcm.club_service.repositories.UpdateMembersRecordRepository;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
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
    private final ClubRoleRepository clubRoleRepository;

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
        List<String> existingRoles = clubRoleRepository.findAllById(roleIds)
                .stream()
                .map(r -> r.getName().toUpperCase())
                .collect(Collectors.toList());

        for (String reqRole : requiredRoles) {
            if (!existingRoles.contains(reqRole)) {
                throw new IllegalArgumentException("Update request must include role: " + reqRole);
            }
        }

        // 3. Tạo entity UpdateMembersRecord + items
        UpdateMembersRecord record = UpdateMembersMapper.toRecord(clubId, senderId, request);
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
    public List<MemberUpdateItemRequest> approveUpdateMembersRequest(UUID requestId) {
        UUID adminId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("User not logged in"));

        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can approve requests");
        }

        UpdateMembersRecord record = recordRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("UpdateMembersRequest not found: " + requestId));

        if (record.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("Request is already processed: " + record.getStatus());
        }

        UUID clubId = record.getClubId();

        // 1. Lấy tất cả member hiện tại trong club có role khác MEMBER
        List<UUID> requestedMemberIds = record.getItems().stream()
                .map(UpdateMemberItem::getMemberId)
                .toList();

        // 2. Cập nhật role cho các member có trong request
        for (UpdateMemberItem item : record.getItems()) {
            memberService.updateMemberRole(item.getMemberId(), item.getRoleId());
        }

        // 3. Downgrade các member còn lại không nằm trong danh sách request về MEMBER
        List<MemberUpdateItemRequest> updatedList = UpdateMembersMapper.toResponseList(record);

        // 4. Update status request
        record.setStatus(RequestStatus.APPROVED);
        recordRepository.save(record);

        return updatedList;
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
