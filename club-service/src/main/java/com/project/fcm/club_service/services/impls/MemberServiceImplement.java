package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.User;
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

    private final MemberRepository studentClubRepository;
    private final UserRepository userRepository;
    private final ClubRepository clubRepository;
    private final ClubRoleRepository clubRoleRepository;

    @Override
    public List<MemberResponse> getMembersByClubId(UUID clubId) {
        List<Member> members = studentClubRepository.findAllByClubId(clubId);
        return members.stream().map(sc -> {
            MemberResponse dto = new MemberResponse();
            dto.setId(sc.getUser().getId());
            dto.setName(sc.getUser().getName());
            dto.setCode(sc.getUser().getCode());
            dto.setEmail(sc.getUser().getEmail());
            dto.setRoleName(sc.getClubRole() != null ? sc.getClubRole().getName() : null);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public void registerToClub(UUID userId, UUID clubId) {
        boolean exists = studentClubRepository.existsByUserIdAndClubId(userId, clubId);
        if (exists) {
            throw new IllegalArgumentException("User already registered in this club.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("Club not found"));

        Member sc = new Member();
        sc.setUser(user);
        sc.setClub(club);

        studentClubRepository.save(sc);
    }

    @Override
    public void unregisterFromClub(UUID userId, UUID clubId) {
        Member sc = studentClubRepository
                .findByUserIdAndClubId(userId, clubId)
                .orElseThrow(() -> new NoSuchElementException("User not part of this club"));

        studentClubRepository.delete(sc);
    }

    @Override
    @Transactional
    public void updateMemberRole(UUID studentClubId, UUID newClubRoleId) {
        try {
            Member studentClub = studentClubRepository.findById(studentClubId)
                    .orElseThrow(() -> new NoSuchElementException("StudentClub not found"));

            ClubRole newRole = clubRoleRepository.findById(newClubRoleId)
                    .orElseThrow(() -> new NoSuchElementException("ClubRole not found"));

            studentClub.setClubRole(newRole);
            studentClubRepository.save(studentClub);
        } catch (NoSuchElementException e) {
            throw e; // giữ nguyên để controller xử lý
        } catch (Exception e) {
            throw new RuntimeException("Error while updating member role", e);
        }
    }

}
