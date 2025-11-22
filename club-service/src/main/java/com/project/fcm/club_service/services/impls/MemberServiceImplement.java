package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.clients.UserClient;
import com.project.fcm.club_service.dtos.responses.KickMemberResponse;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.UserResponse;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.models.TreasurerBankInfo;
import com.project.fcm.club_service.repositories.TreasurerBankInfoRepository;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.MemberMapper;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.services.MemberService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MemberServiceImplement implements MemberService {

        private final MemberRepository memberRepository;
        private final ClubRepository clubRepository;
        private final ClubRoleRepository clubRoleRepository;
        private final TreasurerBankInfoRepository bankInfoRepository;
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
                String role = SecurityUtil.getCurrentUserRole();
                if (!"STUDENT".equalsIgnoreCase(role)) {
                        throw new IllegalStateException("Only STUDENT role can join clubs. Admins cannot join.");
                }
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
                Member member = memberRepository.findById(memberId)
                                .orElseThrow(() -> new NoSuchElementException("Member not found"));

                ClubRole newRole = clubRoleRepository.findById(newClubRoleId)
                                .orElseThrow(() -> new NoSuchElementException("Club Role not found"));

                member.setClubRole(newRole);
                member.setStatus(MemberStatus.ACTIVE);

                memberRepository.save(member);

                if (newRole.getName().equals("treasurer")) {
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
                // TODO: gửi event/message nếu cần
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
                        reason = "No reason provided";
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
        public String getJoinStatus(UUID userId, UUID clubId) {
                return memberRepository.findByUserIdAndClubId(userId, clubId)
                                .map(member -> member.getStatus().name()) // giả sử status là enum ACTIVE / PENDING
                                .orElse("NONE"); // chưa tham gia
        }

        @Override
        @Transactional
        public String cleanUpOutMembers(UUID clubId) {
                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new NoSuchElementException("Club not found with id: " + clubId));

                List<Member> members = memberRepository.findByClub(club);

                List<Member> outMembers = members.stream()
                                .filter(m -> m.getStatus() == MemberStatus.OUT)
                                .toList();

                if (!outMembers.isEmpty()) {
                        memberRepository.deleteAll(outMembers);

                        // Lấy danh sách tên member đã xóa
                        List<String> names = outMembers.stream()
                                        .map(Member::getName)
                                        .toList();

                        return "Removed " + outMembers.size() + " member(s) from club '" + club.getName() + "': "
                                        + String.join(", ", names);
                } else {
                        return "No members to remove in club: " + club.getName();
                }
        }

}
