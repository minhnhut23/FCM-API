package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.clients.UserClient;
import com.project.fcm.club_service.dtos.requests.MemberDraft;
import com.project.fcm.club_service.dtos.requests.MemberRequestDTO;
import com.project.fcm.club_service.dtos.responses.*;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.messaging.NotificationSender;
import com.project.fcm.club_service.models.*;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;
import com.project.fcm.club_service.models.enums.MemberRequestType;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.repositories.*;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.MemberMapper;
import com.project.fcm.club_service.utils.mappers.MemberRequestMapper;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MemberServiceImplement implements MemberService {

        private final MemberRepository memberRepository;
        private final MemberRequestRepository memberRequestRepository;
        private final ClubRepository clubRepository;
        private final ClubRoleRepository clubRoleRepository;
        private final UserClient userClient;
        private final ConversationSender conversationSender;
        private final NotificationSender notificationSender;

        @Override
        public Page<MemberResponse> getMembersByClubId(
                        UUID clubId, MemberStatus status, String keyword, Pageable pageable) {
                return memberRepository.findByClubWithFilter(clubId, status, keyword, pageable)
                                .map(MemberMapper::toResponse);
        }

        // @Override
        // @Transactional
        // public void updateMemberRole(UUID memberId, int newPriority) {

        // UUID currentUserId = SecurityUtil.getCurrentUserId()
        // .orElseThrow(() -> new IllegalStateException("User is not logged in"));

        // Member member = memberRepository.findById(memberId)
        // .orElseThrow(() -> new NoSuchElementException("Member not found"));

        // Club club = member.getClub();

        // // current user trong club
        // Member currentUser = memberRepository.findByUserIdAndClubId(currentUserId,
        // club.getId())
        // .orElseThrow(() -> new AccessDeniedException("You are not a member of this
        // club"));

        // int currentUserPriority = currentUser.getClubRole().getPriority();
        // if (currentUserPriority > 1) {
        // throw new AccessDeniedException("Only high-priority roles can update member
        // roles");
        // }

        // // role mới theo priority
        // ClubRole newRole = clubRoleRepository.findByClubAndPriority(club,
        // newPriority)
        // .orElseThrow(() -> new NoSuchElementException("Club role not found"));

        // // nếu role này chỉ được 1 người giữ → đẩy người cũ xuống MEMBER (priority 4)
        // memberRepository.findByClubAndClubRole_Priority(club, newPriority)
        // .filter(holder -> !holder.getId().equals(memberId))
        // .ifPresent(holder -> {
        // memberRole = clubRoleRepository.findByClubAndPriority(club, 4)
        // .orElseThrow(() -> new NoSuchElementException(
        // "Default MEMBER role not found"));
        // holder.setClubRole(memberRole);
        // memberRepository.save(holder);
        // });

        // // gán role mới
        // member.setClubRole(newRole);
        // memberRepository.save(member);

        // // Treasurer (priority 2) → tạo bank info
        // if (newPriority == 2) {
        // TreasurerBankInfo bankInfo = bankInfoRepository.findByTreasurer(member)
        // .orElseGet(() -> {
        // TreasurerBankInfo info = new TreasurerBankInfo();
        // info.setTreasurer(member);
        // return info;
        // });
        // bankInfoRepository.save(bankInfo);
        // }
        // }

        @Override
        public String getJoinStatus(UUID userId, UUID clubId) {
                return memberRepository.findByUserIdAndClubId(userId, clubId)
                                .map(member -> member.getStatus().name())
                                .orElse("NONE");
        }

        @Override
        public MemberResponse getMemberById(UUID clubId, UUID memberId) {
                Member member = memberRepository.findByUserIdAndClubId(memberId, clubId)
                                .orElseThrow(() -> new RuntimeException("Student not in club"));
                return MemberMapper.toResponse(member);
        }

        @Override
        public List<UUID> getClubIdsUserJoined(UUID userId) {
                return memberRepository.findByUserIdAndStatus(userId, MemberStatus.ACTIVE)
                                .stream()
                                .map(m -> m.getClub().getId())
                                .collect(Collectors.toList());
        }

        @Override
        @Transactional
        public List<MemberStatistic> getMemberStatistics(UUID userId, LocalDate startDate, LocalDate endDate) {
                // Lấy tất cả member của user
                List<Member> members = memberRepository.findByUserId(userId);

                List<MemberStatistic> statistics = new ArrayList<>();

                for (Member member : members) {
                        LocalDate joined = member.getJoinedDate().toLocalDate(); // lấy LocalDate
                        LocalDate left = member.getLeftDate() != null ? member.getLeftDate().toLocalDate() : null;

                        // Xét active trong khoảng endDate
                        boolean activeAtEnd = (joined.isBefore(endDate) || joined.isEqual(endDate))
                                        && (left == null || left.isAfter(endDate));

                        // Chỉ lấy những member mà joined trước endDate
                        if (!joined.isAfter(endDate)) {
                                statistics.add(MemberStatistic.builder()
                                                .clubId(member.getClub().getId())
                                                .clubName(member.getClub().getName())
                                                .joinDate(joined)
                                                .leaveDate(left)
                                                .activeAtEnd(activeAtEnd)
                                                .build());
                        }
                }

                return statistics;
        }

        @Override
        public boolean isPresidentOfClub(UUID userId, UUID clubId) {
                int PRESIDENT_PRIORITY = 0;

                if (clubId != null) {
                        return memberRepository.existsByUserIdAndClubIdAndClubRole_Priority(
                                        userId,
                                        clubId,
                                        PRESIDENT_PRIORITY);
                }

                return memberRepository.existsByUserIdAndClubRole_Priority(
                                userId,
                                PRESIDENT_PRIORITY);
        }

        private ClubRole getOrCreateClubRoleFromBasic(UUID basicRoleId, Club club) {

                // 1. role basic
                ClubRole basicRole = clubRoleRepository
                                .findById(basicRoleId)
                                .filter(r -> r.getClub() == null)
                                .orElseThrow(() -> new IllegalArgumentException("Role is not basic role"));

                int priority = basicRole.getPriority();

                // 2. role đã clone cho club?
                Optional<ClubRole> existingRole = clubRoleRepository.findByClubAndPriority(club, priority);

                if (existingRole.isPresent()) {
                        return existingRole.get(); // dùng lại, KHÔNG clone
                }

                // 3. clone đúng 1 lần
                return clubRoleRepository.save(
                                ClubRole.builder()
                                                .name(basicRole.getName())
                                                .priority(priority)
                                                .club(club)
                                                .build());
        }

        @Override
        @Transactional
        public List<UUID> createMembersFromDraft(List<MemberDraft> memberRequests, Club club) {

                List<Member> members = memberRequests.stream()
                                .map(mr -> {
                                        UserResponse user = userClient.getUserById(mr.getUserId());

                                        ClubRole role = null;
                                        if (mr.getRoleId() != null) {
                                                role = getOrCreateClubRoleFromBasic(mr.getRoleId(), club);
                                        }

                                        return Member.builder()
                                                        .userId(mr.getUserId())
                                                        .name(user.getName())
                                                        .code(user.getCode())
                                                        .clubRole(role)
                                                        .status(MemberStatus.ACTIVE)
                                                        .joinedDate(LocalDateTime.now())
                                                        .club(club)
                                                        .build();
                                })
                                .toList();

                memberRepository.saveAll(members);

                return members.stream()
                                .map(Member::getUserId)
                                .toList();
        }

        @Override
        public List<UUID> getManagedClub(UUID userId) {
                int MANAGER_PRIORITY = 4;

                return memberRepository.findByUserIdAndClubRole_PriorityLessThan(userId, MANAGER_PRIORITY)
                                .stream()
                                .map(Member::getClub)
                                .filter(club -> club.getStatus() != ClubStatus.DELETED)
                                .map(Club::getId)
                                .distinct()
                                .toList();
        }

        @Override
        public List<UUID> getPresidentClubIds() {

                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not logged in"));

                int PRESIDENT_PRIORITY = 0;

                return memberRepository
                                .findByUserIdAndClubRole_Priority(userId, PRESIDENT_PRIORITY)
                                .stream()
                                .map(Member::getClub)
                                .filter(club -> club.getStatus() != ClubStatus.DELETED)
                                .map(Club::getId)
                                .distinct()
                                .toList();
        }

        @Override
        @Transactional
        public Page<MemberRequestResponse> getAllMemberRequests(
                        UUID clubId,
                        MemberRequestType type,
                        MemberRequestStatus status,
                        Pageable pageable) {
                // ----- TYPE -----
                List<MemberRequestType> types = (type == null)
                                ? List.of(MemberRequestType.JOIN, MemberRequestType.LEAVE)
                                : List.of(type);

                // ----- STATUS -----
                List<MemberRequestStatus> statuses = (status == null)
                                ? List.of(MemberRequestStatus.PENDING)
                                : List.of(status);

                return memberRequestRepository
                                .findByClubIdAndTypeInAndStatusIn(clubId, types, statuses, pageable)
                                .map(MemberRequestMapper::toResponse);
        }

        @Override
        public MemberRequestResponse getMemberRequestById(UUID requestId) {
                MemberRequest request = memberRequestRepository.findById(requestId)
                                .orElseThrow(() -> new NoSuchElementException("Member request not found"));
                return MemberRequestMapper.toResponse(request);
        }

        @Override
        @Transactional
        public MemberRequestResponse createMemberRequest(MemberRequestDTO requestDTO) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new IllegalStateException("User is not logged in"));

                Club club = clubRepository.findById(requestDTO.getClubId())
                                .orElseThrow(() -> new NoSuchElementException("Club not found"));

                List<Member> members = memberRepository.findByClub(club);

                // Kiểm tra loại request
                if (requestDTO.getType() == MemberRequestType.JOIN) {
                        if (memberRepository.existsByUserIdAndClubId(userId, club.getId())) {
                                throw new IllegalStateException("You are already a member of this club");
                        }
                        if (memberRequestRepository.existsByUserIdAndClub_IdAndTypeAndStatus(
                                        userId, club.getId(), MemberRequestType.JOIN, MemberRequestStatus.PENDING)) {
                                throw new IllegalStateException(
                                                "You already have a pending join request for this club");
                        }

                        members.stream()
                                .filter(m ->
                                        "PRESIDENT".equals(m.getClubRole().getName())
                                                || "VICE_PRESIDENT".equals(m.getClubRole().getName())
                                )
                                .forEach(m -> {
                                        notificationSender.sendNotification(
                                                m.getUserId(),
                                                "New student send join club request" ,
                                                "/clubs/" + club.getId() + "/member/requests"
                                        );
                                });

                } else if (requestDTO.getType() == MemberRequestType.LEAVE) {
                        Member member = memberRepository.findByUserIdAndClubId(userId, club.getId())
                                        .orElseThrow(() -> new IllegalStateException(
                                                        "You are not a member of this club"));
                        if (memberRequestRepository.existsByUserIdAndClub_IdAndTypeAndStatus(
                                        userId, club.getId(), MemberRequestType.LEAVE, MemberRequestStatus.PENDING)) {
                                throw new IllegalStateException(
                                                "You already have a pending leave request for this club");
                        }

                        members.stream()
                                .filter(m ->
                                        "PRESIDENT".equals(m.getClubRole().getName())
                                                || "VICE_PRESIDENT".equals(m.getClubRole().getName())
                                )
                                .forEach(m -> {
                                        notificationSender.sendNotification(
                                                m.getUserId(),
                                                "A member send leave club request" ,
                                                "/clubs/" + club.getId() + "/member/requests"
                                        );
                                });
                }

                MemberRequest memberRequest = MemberRequest.builder()
                                .userId(userId)
                                .club(club)
                                .type(requestDTO.getType())
                                .reason(requestDTO.getReason())
                                .status(MemberRequestStatus.PENDING)
                                .build();

                memberRequestRepository.save(memberRequest);
                return MemberRequestMapper.toResponse(memberRequest);
        }

        @Override
        @Transactional
        public void cancelMemberRequest(UUID clubId) {
                UUID currentUserId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new IllegalStateException("User not logged in"));

                Optional<MemberRequest> joinRequest = memberRequestRepository
                                .findByUserIdAndClub_IdAndTypeAndStatus(currentUserId, clubId, MemberRequestType.JOIN,
                                                MemberRequestStatus.PENDING);
                if (joinRequest.isPresent()) {
                        memberRequestRepository.delete(joinRequest.get());
                        return;
                }

                Optional<MemberRequest> leaveRequest = memberRequestRepository
                                .findByUserIdAndClub_IdAndTypeAndStatus(currentUserId, clubId, MemberRequestType.LEAVE,
                                                MemberRequestStatus.PENDING);
                if (leaveRequest.isPresent()) {
                        memberRequestRepository.delete(leaveRequest.get());
                        return;
                }

                throw new NoSuchElementException("No pending join or leave request to cancel");
        }

        @Override
        @Transactional
        public MemberRequestResponse processMemberRequest(UUID requestId, boolean approved) {
                UUID currentUserId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new IllegalStateException("User is not logged in"));

                MemberRequest request = memberRequestRepository.findById(requestId)
                                .orElseThrow(() -> new NoSuchElementException("Request not found"));
                MemberRequestType type = request.getType();
                UUID clubId = request.getClub().getId();

                // Lấy role hiện tại của user trong club
                Member currentMember = memberRepository.findByUserIdAndClubId(currentUserId, clubId)
                                .orElseThrow(() -> new AccessDeniedException("You are not a member of this club"));

                int currentPriority = currentMember.getClubRole().getPriority();
                if (currentPriority > 1) { // chỉ priority 0 hoặc 1 mới được duyệt
                        throw new AccessDeniedException("You do not have permission to process requests");
                }

                if (request.getStatus() != MemberRequestStatus.PENDING) {
                        throw new IllegalStateException("Request has already been processed");
                }

                request.setProcessedBy(currentUserId);

                if (approved) {
                        if (type == MemberRequestType.JOIN) {
                                ClubRole memberRole = clubRoleRepository.findByClubAndPriority(request.getClub(), 4)
                                                .orElseThrow(() -> new NoSuchElementException(
                                                                "Member role (priority 4) not found"));

                                UserResponse user = userClient.getUserById(request.getUserId());
                                Member member = Member.builder()
                                                .userId(request.getUserId())
                                                .name(user.getName())
                                                .code(user.getCode())
                                                .club(request.getClub())
                                                .clubRole(memberRole)
                                                .status(MemberStatus.ACTIVE)
                                                .build();
                                memberRepository.save(member);

                                request.setStatus(MemberRequestStatus.APPROVED);

                                conversationSender.sendAddUserToConversation(request.getClub().getName(),
                                                request.getUserId());
                                notificationSender.sendNotification(request.getUserId(),
                                                "Your join request has been approved", "/clubs/" + clubId);

                        } else if (type == MemberRequestType.LEAVE) {
                                Member member = memberRepository.findByUserIdAndClubId(request.getUserId(), clubId)
                                                .orElseThrow(() -> new NoSuchElementException("Member not found"));

                                member.setStatus(MemberStatus.OUT);
                                member.setLeftDate(LocalDateTime.now());
                                memberRepository.save(member);
                                request.setStatus(MemberRequestStatus.APPROVED);

                                notificationSender.sendNotification(request.getUserId(),
                                                "Your leave request has been approved", "/clubs/" + clubId);
                        }
                } else {
                        request.setStatus(MemberRequestStatus.REJECTED);
                        notificationSender.sendNotification(request.getUserId(),
                                        "Your request has been rejected", "/clubs/" + clubId);
                }

                memberRequestRepository.save(request);
                return MemberRequestMapper.toResponse(request);
        }

        @Override
        @Transactional
        public MemberRequestResponse kickMember(UUID memberId, String reason) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new IllegalStateException("User is not logged in"));

                Member member = memberRepository.findById(memberId)
                                .orElseThrow(() -> new NoSuchElementException("Member not found"));

                UUID clubId = member.getClub().getId();

                if (!memberRepository.existsByUserIdAndClubIdAndClubRole_Priority(userId, clubId, 0)) {
                        throw new AccessDeniedException("Only president can kick members");
                }

                if (reason == null || reason.isBlank()) {
                        reason = "No reason provided";
                }

                member.setStatus(MemberStatus.OUT);
                member.setLeftDate(LocalDateTime.now());
                memberRepository.save(member);

                MemberRequest kickRequest = MemberRequest.builder()
                                .userId(member.getUserId())
                                .club(member.getClub())
                                .type(MemberRequestType.KICK)
                                .status(MemberRequestStatus.APPROVED)
                                .reason(reason)
                                .processedBy(userId)
                                .build();

                memberRequestRepository.save(kickRequest);

                notificationSender.sendNotification(
                                member.getUserId(),
                                "You have been removed from the club " + member.getClub().getName(),
                                null);

                return MemberRequestMapper.toResponse(kickRequest);
        }

}
