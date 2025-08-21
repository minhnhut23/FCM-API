package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.User;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.repositories.UserRepository;
import com.project.fcm.club_service.services.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class MemberServiceImplement implements MemberService {

    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final ClubRepository clubRepository;
    private final ClubRoleRepository clubRoleRepository;

    @Override
    public List<MemberResponse> getMembersByClubId(UUID clubId) {
        List<Member> members = memberRepository.findAllByClubId(clubId);
        return members.stream().map(sc -> {
            MemberResponse member = new MemberResponse();
            member.setId(sc.getId());
            member.setName(sc.getUser().getName());
            member.setCode(sc.getUser().getCode());
            member.setEmail(sc.getUser().getEmail());
            member.setStatus(sc.getStatus());
            member.setRoleName(sc.getClubRole() != null ? sc.getClubRole().getName() : null);
            return member;
        }).collect(Collectors.toList());
    }

    @Override
    public void joinClub(UUID userId, UUID clubId) {
        boolean exists = memberRepository.existsByUserIdAndClubId(userId, clubId);
        if (exists) {
            throw new IllegalArgumentException("User already registered in this club.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("Club not found"));

        Member member = new Member();
        member.setUser(user);
        member.setClub(club);
        member.setClubRole(clubRoleRepository.findByNameIgnoreCase("MEMBER")
                .orElseThrow(() -> new NoSuchElementException("Default club role not found")));
        member.setStatus(MemberStatus.PENDING);
        memberRepository.save(member);
    }

    @Override
    public void cancelJoinClub(UUID userId, UUID clubId) {
        Member sc = memberRepository
                .findByUserIdAndClubId(userId, clubId)
                .orElseThrow(() -> new NoSuchElementException("User not part of this club"));

        if (sc.getStatus() != MemberStatus.PENDING) {
            throw new IllegalStateException("Only pending membership can be cancelled");
        }

        memberRepository.delete(sc);
    }

    @Override
    @Transactional
    public void updateMemberRole(UUID memberId, UUID newClubRoleId) {
        try {
            Member member = memberRepository.findById(memberId)
                    .orElseThrow(() -> new NoSuchElementException("Member not found"));

            ClubRole newRole = clubRoleRepository.findById(newClubRoleId)
                    .orElseThrow(() -> new NoSuchElementException("Club Role not found"));

            member.setClubRole(newRole);
            member.setStatus(MemberStatus.ACTIVE);
            memberRepository.save(member);
        } catch (NoSuchElementException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error while updating member role", e);
        }
    }

    @Override
    @Transactional
    public void acceptMember(UUID memberId) {
        try {
            Member member = memberRepository.findById(memberId)
                    .orElseThrow(() -> new NoSuchElementException("Member not found with id: " + memberId));

            member.setStatus(MemberStatus.ACTIVE);
            memberRepository.save(member);

            // TODO: Thêm logic thông báo
        } catch (NoSuchElementException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error while accepting member", e);
        }
    }

    @Override
    @Transactional
    public void rejectMember(UUID memberId) {
        try {
            Member member = memberRepository.findById(memberId)
                    .orElseThrow(() -> new NoSuchElementException("Member not found with id: " + memberId));

            memberRepository.delete(member);

            // TODO: Thêm logic thông báo
        } catch (NoSuchElementException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error while rejecting member", e);
        }
    }

}
