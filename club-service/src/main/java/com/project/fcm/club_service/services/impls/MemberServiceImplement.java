package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.responses.KickMemberResponse;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.TreasurerBankInfo;
import com.project.fcm.club_service.repositories.TreasurerBankInfoRepository;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MemberServiceImplement implements MemberService {

    private final MemberRepository memberRepository;
    private final ClubRepository clubRepository;
    private final ClubRoleRepository clubRoleRepository;
    private final TreasurerBankInfoRepository bankInfoRepository;

    @Override
    public Page<MemberResponse> getMembersByClubId(UUID clubId, MemberStatus status, String search, Pageable pageable) {
        Page<Member> members = memberRepository.findByClubWithFilter(clubId, status, search, pageable);
        return members.map(MemberMapper::toResponse);
    }

    @Override
    public void joinClub(UUID userId, UUID clubId) {
        if (memberRepository.existsByUserIdAndClubId(userId, clubId)) {
            throw new IllegalArgumentException("User already registered in this club.");
        }

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("Club not found"));

        ClubRole defaultRole = clubRoleRepository.findByNameIgnoreCase("MEMBER")
                .orElseThrow(() -> new NoSuchElementException("Default club role not found"));

        Member member = new Member();
        member.setUserId(userId);
        member.setClub(club);
        member.setClubRole(defaultRole);
        member.setStatus(MemberStatus.PENDING);

        memberRepository.save(member);
    }

    @Override
    public void cancelJoinClub(UUID userId, UUID clubId) {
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
    public KickMemberResponse kickMember(UUID memberId, UUID clubId, UUID kickedById, String reason) {
        var member = memberRepository.findById(memberId)
                .orElseThrow(() -> new NoSuchElementException("Member not found"));

        if (!member.getClub().getId().equals(clubId)) {
            throw new IllegalArgumentException("Member does not belong to this club");
        }

        // Cập nhật trạng thái
        member.setStatus(MemberStatus.OUT);
        memberRepository.save(member);

        // TODO Gửi notify (fire-and-forget)

        // Build MemberResponse
        MemberResponse memberResp = MemberMapper.toResponse(member);

        // Build KickMemberResponse
        return KickMemberResponse.builder()
                .message("Member kicked successfully")
                .member(memberResp)
                .reason(reason)
                .kickedById(kickedById)
                .build();
    }

}
