// package com.project.fcm.club_service.services.impls;

// import com.project.fcm.club_service.dtos.requests.UpdateMembersRequestDTO;
// import com.project.fcm.club_service.dtos.responses.MemberUpdateItemResponse;
// import com.project.fcm.club_service.dtos.responses.UpdateMembersResponse;
// import com.project.fcm.club_service.dtos.requests.UpdateMembersItemRequest;
// import com.project.fcm.club_service.models.Club;
// import com.project.fcm.club_service.models.ClubRole;
// import com.project.fcm.club_service.models.Member;
// import com.project.fcm.club_service.models.TreasurerBankInfo;
// import com.project.fcm.club_service.models.UpdateMemberItem;
// import com.project.fcm.club_service.models.UpdateMembersRequest;
// import com.project.fcm.club_service.models.enums.MemberRequestStatus;
// import com.project.fcm.club_service.repositories.ClubRepository;
// import
// com.project.fcm.club_service.repositories.UpdateMembersRecordRepository;
// import com.project.fcm.club_service.repositories.ClubRoleRepository;
// import com.project.fcm.club_service.repositories.MemberRepository;
// import com.project.fcm.club_service.repositories.TreasurerBankInfoRepository;
// import com.project.fcm.club_service.services.MemberService;
// import com.project.fcm.club_service.services.UpdateMembersService;
// import com.project.fcm.club_service.utils.SecurityUtil;
// import com.project.fcm.club_service.utils.mappers.UpdateMembersMapper;

// import lombok.RequiredArgsConstructor;
// import org.springframework.security.access.AccessDeniedException;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import java.util.*;
// import java.util.stream.Collectors;

// @Service
// @RequiredArgsConstructor
// public class UpdateMembersServiceImpl implements UpdateMembersService {

// private final UpdateMembersRecordRepository updateRequestRepository;
// private final MemberRepository memberRepository;
// private final ClubRoleRepository clubRoleRepository;

// @Override
// @Transactional
// public UpdateMembersResponse send(UpdateMembersRequestDTO requestDTO) {
// UUID senderId = SecurityUtil.getCurrentUserId()
// .orElseThrow(() -> new IllegalStateException("User not logged in"));

// Member president =
// memberRepository.findByUserIdAndClubRole_Priority(senderId, 0)
// .orElseThrow(() -> new AccessDeniedException("Only president can send update
// request"));

// Club club = president.getClub();

// if (requestDTO.getMembers().size() < 5) {
// throw new IllegalArgumentException("The update request must include at least
// 5 members");
// }

// List<ClubRole> roles = clubRoleRepository.findAllById(
// requestDTO.getMembers().stream()
// .map(UpdateMembersItemRequest::getRoleId)
// .toList());

// // Map priority => số lượng
// Map<Integer, Long> priorityCount = roles.stream()
// .collect(Collectors.groupingBy(ClubRole::getPriority,
// Collectors.counting()));

// // Validate priority
// if (priorityCount.getOrDefault(0, 0L) != 1) {
// throw new IllegalArgumentException("There must be exactly 1 member with
// priority 0 (PRESIDENT)");
// }
// if (priorityCount.getOrDefault(1, 0L) < 1) {
// throw new IllegalArgumentException("There must be at least 1 member with
// priority 1 (VICE-PRESIDENT)");
// }
// if (priorityCount.getOrDefault(2, 0L) < 1) {
// throw new IllegalArgumentException("There must be at least 1 member with
// priority 2 (TREASURER)");
// }

// // Query tất cả member 1 lần
// Set<UUID> memberIds = requestDTO.getMembers().stream()
// .map(UpdateMembersItemRequest::getMemberId)
// .collect(Collectors.toSet());

// Map<UUID, Member> memberMap = memberRepository.findAllById(memberIds)
// .stream()
// .collect(Collectors.toMap(Member::getId, m -> m));

// // Tạo entity UpdateMembersRecord + items
// UpdateMembersRequest record = new UpdateMembersRequest();
// record.setClub(club);
// record.setSenderId(senderId);
// record.setStatus(MemberRequestStatus.PENDING);

// List<UpdateMemberItem> items = requestDTO.getMembers().stream()
// .map(m -> {
// Member memberEntity = memberMap.get(m.getMemberId());
// if (memberEntity == null)
// throw new RuntimeException("Member not found: " + m.getMemberId());

// ClubRole role = clubRoleRepository.findById(m.getRoleId())
// .orElseThrow(() -> new RuntimeException("Role not found!"));

// UpdateMemberItem item = new UpdateMemberItem();
// item.setMember(memberEntity);
// item.setRole(role);
// item.setRequest(record);
// return item;
// }).toList();

// record.setItems(items);
// updateRequestRepository.save(record);

// // Trả về DTO response
// return UpdateMembersMapper.toResponse(record);
// }

// // @Override
// // @Transactional
// // public List<MemberUpdateItemResponse> approveUpdateMembersRequest(UUID
// // requestId) {

// // if (!SecurityUtil.isCurrentUserAdmin()) {
// // throw new AccessDeniedException("Only admin can approve requests");
// // }

// // UpdateMembersRecord record = recordRepository.findById(requestId)
// // .orElseThrow(() -> new NoSuchElementException("Request not found"));

// // if (record.getStatus() != MemberRequestStatus.PENDING) {
// // throw new IllegalStateException("Request already processed");
// // }

// // UUID clubId = record.getClub().getId();

// // // Lấy tất cả member hiện tại trong club
// // List<Member> currentMembers = memberRepository.findByClubId(clubId);

// // // Convert request items → Map(memberId → newRoleId)
// // Map<UUID, UUID> requestRoleMap = record.getItems().stream()
// // .collect(Collectors.toMap(
// // i -> i.getMember().getId(),
// // i -> i.getRole().getId()));

// // // Lấy role MEMBER theo priority 4
// // ClubRole memberRole =
// // clubRoleRepository.findByClubAndPriority(record.getClub(), 4)
// // .orElseThrow(() -> new RuntimeException("Default MEMBER role not found"));

// // List<MemberUpdateItemResponse> results = new ArrayList<>();

// // for (Member member : currentMembers) {

// // UUID oldRoleId = member.getClubRole().getId();
// // UUID newRoleId = requestRoleMap.get(member.getId());

// // if (newRoleId != null) {
// // // CASE 1: Nằm trong request → UPDATE role
// // if (!oldRoleId.equals(newRoleId)) {
// // memberService.updateMemberRole(member.getId(), newRoleId);

// // // Xử lý Treasuer nếu priority = 2
// // ClubRole newRole = clubRoleRepository.findById(newRoleId)
// // .orElseThrow(() -> new NoSuchElementException("ClubRole not found"));

// // if (newRole.getPriority() == 2) {
// // TreasurerBankInfo bankInfo = bankInfoRepository.findByTreasurer(member)
// // .orElseGet(() -> {
// // TreasurerBankInfo info = new TreasurerBankInfo();
// // info.setTreasurer(member);
// // return info;
// // });
// // bankInfoRepository.save(bankInfo);
// // }

// // results.add(MemberUpdateItemResponse.builder()
// // .memberId(member.getId())
// // .oldRoleId(oldRoleId)
// // .newRoleId(newRoleId)
// // .action("UPDATE")
// // .build());
// // } else {
// // // CASE 2: Role giữ nguyên → KEEP (trừ MEMBER priority 4)
// // if (member.getClubRole().getPriority() != 4) {
// // results.add(MemberUpdateItemResponse.builder()
// // .memberId(member.getId())
// // .oldRoleId(oldRoleId)
// // .newRoleId(oldRoleId)
// // .action("KEEP")
// // .build());
// // }
// // }

// // } else {
// // // CASE 3: Không có trong request → DOWNGRADE về MEMBER (priority 4)
// // if (member.getClubRole().getPriority() != 4) {
// // memberService.updateMemberRole(member.getId(), memberRole.getId());

// // results.add(MemberUpdateItemResponse.builder()
// // .memberId(member.getId())
// // .oldRoleId(oldRoleId)
// // .newRoleId(memberRole.getId())
// // .action("DOWNGRADE")
// // .build());
// // }
// // // CASE 4: đang MEMBER và giữ nguyên → KHÔNG GHI
// // }
// // }

// // // Đổi trạng thái request
// // record.setStatus(MemberRequestStatus.APPROVED);
// // recordRepository.save(record);

// // return results;
// // }

// }