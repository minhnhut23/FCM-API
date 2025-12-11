package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.clients.UserClient;
import com.project.fcm.club_service.dtos.requests.LeaveClubFormRequest;
import com.project.fcm.club_service.dtos.requests.MemberRequest;
import com.project.fcm.club_service.dtos.responses.*;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.models.*;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.LeaveClubStatus;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.repositories.*;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.LeaveClubFormMapper;
import com.project.fcm.club_service.utils.mappers.MemberMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MemberServiceImplement implements MemberService {

        private final MemberRepository memberRepository;
        private final ClubRepository clubRepository;
        private final ClubRoleRepository clubRoleRepository;
        private final TreasurerBankInfoRepository bankInfoRepository;
        private final LeaveClubRepository leaveClubRepository;
        private final UserClient userClient;
        private final ConversationSender conversationSender;

        @Override
        public Page<MemberResponse> getMembersByClubId(UUID clubId, MemberStatus status, String search,
                        Pageable pageable) {
                Page<Member> members = memberRepository.findByClubWithFilter(clubId, status, search, pageable);
                return members.map(MemberMapper::toResponse);
        }

        @Override
        public void joinClub(UUID clubId) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new IllegalStateException("User is not logged in"));
                if (!SecurityUtil.hasRole("STUDENT"))
                        throw new IllegalStateException("Only student can join club");

                memberRepository.findByUserIdAndClubId(userId, clubId)
                                .ifPresent(member -> {
                                        if (member.getStatus() == MemberStatus.PENDING) {
                                                throw new IllegalStateException(
                                                                "You have already requested to join. Please wait for approval.");
                                        } else if (member.getStatus() == MemberStatus.ACTIVE) {
                                                throw new IllegalStateException(
                                                                "You are already a member of this club.");
                                        }
                                });

                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new NoSuchElementException("Club not found"));

                ClubRole defaultRole = clubRoleRepository.findByNameIgnoreCase("MEMBER")
                                .orElseThrow(() -> new NoSuchElementException("Default club role not found"));

                UserResponse user = userClient.getUserById(userId);
                if (user == null) {
                        throw new IllegalStateException("Cannot fetch user info from identify-service.");
                }

                Member member = new Member();
                member.setUserId(userId);
                member.setClub(club);
                member.setName(user.getName());
                member.setCode(user.getCode());
                member.setClubRole(defaultRole);
                member.setStatus(MemberStatus.PENDING);

                memberRepository.save(member);
        }

        @Override
        public void cancelJoinClub(UUID clubId) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new IllegalStateException("User is not logged in"));

                Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
                                .orElseThrow(() -> new NoSuchElementException("User not part of this club"));

                if (member.getStatus() != MemberStatus.PENDING) {
                        throw new IllegalStateException("Only pending membership can be cancelled");
                }

                memberRepository.delete(member);
        }

        @Override
        @Transactional
        public void updateMemberRole(UUID memberId, UUID newClubRoleId) {

                UUID currentUserId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new IllegalStateException("User is not logged in"));

                Member member = memberRepository.findById(memberId)
                                .orElseThrow(() -> new NoSuchElementException("Member not found"));

                UUID clubId = member.getClub().getId();

                if (!hasRole(currentUserId, clubId, "president")) {
                        throw new AccessDeniedException("Only president can update member roles");
                }

                ClubRole newRole = clubRoleRepository.findById(newClubRoleId)
                                .orElseThrow(() -> new NoSuchElementException("Club Role not found"));

                Member currentHolder = memberRepository
                                .findByClubIdAndClubRoleId(clubId, newClubRoleId)
                                .orElse(null);

                if (currentHolder != null && !currentHolder.getId().equals(memberId)) {
                        ClubRole memberRole = clubRoleRepository
                                        .findByNameIgnoreCaseAndClubId("member", clubId)
                                        .orElseThrow(() -> new NoSuchElementException("Member role not found"));
                        currentHolder.setClubRole(memberRole);
                        memberRepository.save(currentHolder);
                }

                member.setClubRole(newRole);
                memberRepository.save(member);

                if (newRole.getName().equalsIgnoreCase("treasurer")) {
                        TreasurerBankInfo bankInfo = bankInfoRepository
                                        .findByTreasurer(member)
                                        .orElseGet(() -> {
                                                TreasurerBankInfo info = new TreasurerBankInfo();
                                                info.setTreasurer(member);
                                                return info;
                                        });

                        bankInfoRepository.save(bankInfo);
                }
        }

        @Override
        @Transactional
        public void updateMemberStatus(UUID memberId, MemberStatus newStatus) {
                Member member = memberRepository.findById(memberId)
                                .orElseThrow(() -> new NoSuchElementException("Member not found with id: " + memberId));

                member.setStatus(newStatus);
                memberRepository.save(member);

                conversationSender.sendAddUserToConversation(
                                member.getClub().getName(),
                                member.getUserId());
        }

        @Override
        public boolean hasRole(UUID userId, UUID clubId, String roleName) {
                return memberRepository.findByUserIdAndClubId(userId, clubId)
                                .map(member -> member.getClubRole() != null &&
                                                member.getClubRole().getName().equalsIgnoreCase(roleName))
                                .orElse(false);

        }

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
        public void deleteMember(UUID memberId) {
                if (!memberRepository.existsById(memberId)) {
                        throw new NoSuchElementException("Member not found");
                }
                memberRepository.deleteById(memberId);
        }

        @Override
        public KickMemberResponse kickMember(UUID memberId, UUID clubId, String reason) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new IllegalStateException("User is not logged in"));

                if (!hasRole(userId, clubId, "president")) {
                        throw new AccessDeniedException("Only president can kick members");
                }

                if (reason == null || reason.isBlank()) {
                        throw new IllegalArgumentException("Reason is required.");
                }

                var member = memberRepository.findById(memberId)
                                .orElseThrow(() -> new NoSuchElementException("Member not found"));

                if (!member.getClub().getId().equals(clubId)) {
                        throw new IllegalArgumentException("Member does not belong to this club");
                }

                member.setStatus(MemberStatus.OUT);
                memberRepository.save(member);

                MemberResponse memResponse = MemberMapper.toResponse(member);

                return KickMemberResponse.builder()
                                .message("Member kicked successfully")
                                .member(memResponse)
                                .reason(reason)
                                .kickedById(userId)
                                .build();
        }

        @Override
        @Transactional
        public CleanupResponse cleanUpOutMembers(UUID clubId) {
                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new NoSuchElementException("Club not found with id: " + clubId));

                List<Member> members = memberRepository.findByClub(club);

                List<Member> outMembers = members.stream()
                                .filter(m -> m.getStatus() == MemberStatus.OUT)
                                .toList();

                if (!outMembers.isEmpty()) {
                        memberRepository.deleteAll(outMembers);
                        List<String> names = outMembers.stream()
                                        .map(Member::getName)
                                        .toList();

                        return CleanupResponse.builder()
                                        .message("Removed OUT members successfully")
                                        .removedCount(outMembers.size())
                                        .clubName(club.getName())
                                        .removedMembers(names)
                                        .build();
                }

                return CleanupResponse.builder()
                                .message("No OUT members found")
                                .removedCount(0)
                                .clubName(club.getName())
                                .removedMembers(List.of())
                                .build();
        }

        @Override
        public List<UUID> getClubIdsUserJoined(UUID userId) {
                return memberRepository.findByUserIdAndStatus(userId, MemberStatus.ACTIVE)
                                .stream()
                                .map(m -> m.getClub().getId())
                                .collect(Collectors.toList());
        }

        @Override
        public boolean isPresidentOfClub(UUID userId, UUID clubId) {
                return memberRepository.existsByUserIdAndClubIdAndClubRole_NameIgnoreCase(userId, clubId, "PRESIDENT");
        }

        @Override
        public boolean isPresident(UUID userId) {
                return memberRepository.existsByUserIdAndClubRole_NameIgnoreCase(userId, "PRESIDENT");
        }

        @Override
        @Transactional
        public List<UUID> createMembersFromDraft(List<MemberRequest> memberRequests, Club club) {

                List<Member> members = memberRequests.stream()
                                .map(mr -> {
                                        UserResponse user = userClient.getUserById(mr.getUserId());

                                        ClubRole role = null;
                                        if (mr.getRoleId() != null) {
                                                role = clubRoleRepository.findById(mr.getRoleId())
                                                                .orElseThrow(() -> new IllegalArgumentException(
                                                                                "Role not found: " + mr.getRoleId()));
                                        }

                                        return Member.builder()
                                                        .userId(mr.getUserId())
                                                        .name(user.getName())
                                                        .code(user.getCode())
                                                        .clubRole(role)
                                                        .status(MemberStatus.ACTIVE)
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
                return memberRepository.findByUserIdAndClubRole_NameIgnoreCaseNot(userId, "MEMBER").stream()
                                .map(Member::getClub)
                                .filter(club -> club.getStatus() != ClubStatus.DELETED)
                                .map(Club::getId)
                                .distinct()
                                .toList();
        }

        @Override
        @Transactional
        public LeaveClubFormResponse createLeaveRequest(LeaveClubFormRequest request) {
                UUID currentUserId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not logged in"));

                Member member = memberRepository.findByUserIdAndClubId(currentUserId, request.getClubId())
                                .orElseThrow(() -> new NoSuchElementException(
                                                "Member does not belong to the specified club"));

                if (leaveClubRepository.existsByMember_IdAndMember_Club_IdAndStatus(member.getId(), request.getClubId(),
                                LeaveClubStatus.PENDING)) {
                        throw new IllegalStateException("You already have a pending leave request for this club");
                }

                LeaveClubForm form = new LeaveClubForm();
                form.setMember(member);
                form.setReason(request.getReason());
                form.setStatus(LeaveClubStatus.PENDING);
                form.setCreatedAt(LocalDateTime.now());

                leaveClubRepository.save(form);
                return LeaveClubFormMapper.toResponse(form);
        }

        @Override
        public Page<LeaveClubFormResponse> getAllLeaveRequests(UUID clubId, Pageable pageable) {
                return leaveClubRepository.findByMember_Club_Id(clubId, pageable)
                                .map(LeaveClubFormMapper::toResponse);
        }

        @Override
        public LeaveClubFormResponse getLeaveRequestById(UUID requestId) {
                LeaveClubForm form = leaveClubRepository.findById(requestId)
                                .orElseThrow(() -> new NoSuchElementException("Leave request not found"));
                return LeaveClubFormMapper.toResponse(form);
        }

        @Override
        @Transactional
        public void cancelLeaveRequest(UUID clubId) {

                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not authenticated"));

                LeaveClubForm form = leaveClubRepository
                                .findByMember_UserIdAndMember_Club_IdAndStatus(
                                                userId,
                                                clubId,
                                                LeaveClubStatus.PENDING)
                                .orElseThrow(() -> new IllegalArgumentException("No pending leave request found"));

                leaveClubRepository.delete(form);
        }

        @Override
        @Transactional
        public LeaveClubFormResponse processLeaveRequest(UUID requestId, boolean approved) {
                UUID currentUserId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not logged in"));

                LeaveClubForm form = leaveClubRepository.findById(requestId)
                                .orElseThrow(() -> new NoSuchElementException("Leave request not found"));

                UUID clubId = form.getMember().getClub().getId();

                Member currentMember = memberRepository.findByUserIdAndClubId(currentUserId, clubId)
                                .orElseThrow(() -> new AccessDeniedException("You are not a member of this club"));

                if (!currentMember.getClubRole().getName().equalsIgnoreCase("president")) {
                        throw new AccessDeniedException("Only president can process leave requests");
                }

                if (form.getStatus() != LeaveClubStatus.PENDING) {
                        throw new IllegalStateException("Request has already been processed");
                }

                form.setProcessedBy(currentUserId);

                if (approved) {
                        kickMember(form.getMember().getId(), clubId, "Approved leave request");
                        form.setStatus(LeaveClubStatus.APPROVED);
                } else {
                        form.setStatus(LeaveClubStatus.REJECTED);
                }

                LeaveClubForm saved = leaveClubRepository.save(form);
                return LeaveClubFormMapper.toResponse(saved);
        }

}
