// 📦 services/impls/ClubServiceImpl.java
package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.ClubInfoRequest;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.ClubInfoResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.services.ClubService;
import com.project.fcm.club_service.utils.mappers.ClubMapper;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClubServiceImplement implements ClubService {

    private final ClubRepository clubRepository;
    private final MemberRepository memberRepository;

    @Override
    public ClubInfoResponse getClubIntroduction(UUID clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));
        return ClubMapper.toResponse(club);
    }

    public Page<ClubInfoResponse> getAllClubs(Pageable pageable) {
        return clubRepository.findAll(pageable)
                .map(ClubMapper::toResponse);
    }

    @Override
    public ClubInfoResponse updateClub(UUID clubId, ClubInfoRequest updated) {
        try {
            Club club = clubRepository.findById(clubId)
                    .orElseThrow(() -> new NoSuchElementException("Club with ID " + clubId + " not found."));

            if (updated.getName() == null || updated.getName().trim().isEmpty()) {
                throw new IllegalArgumentException("Club name cannot be empty.");
            }
            // Check for duplicate club name
            boolean isDuplicate = clubRepository.existsByNameIgnoreCaseAndIdNot(updated.getName(), clubId);
            if (isDuplicate) {
                throw new IllegalArgumentException("Club name '" + updated.getName() + "' already exists.");
            }

            // Update with mapper
            ClubMapper.updateClubFromRequest(club, updated);

            Club savedClub = clubRepository.save(club);
            return ClubMapper.toResponse(savedClub);

        } catch (IllegalArgumentException | NoSuchElementException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("An unexpected error occurred while updating club. Please try again later.", e);
        }
    }

    @Override
    public List<ClubInfoResponse> searchClubsByName(String keyword) {
        return clubRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(ClubMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MemberResponse> getMembersByClubId(UUID clubId) {
        List<Member> members = memberRepository.findAllByClubId(clubId);
        return members.stream().map(sc -> {
            MemberResponse member = new MemberResponse();
            member.setId(sc.getUser().getId());
            member.setName(sc.getUser().getName());
            member.setCode(sc.getUser().getCode());
            member.setEmail(sc.getUser().getEmail());
            member.setRoleName(sc.getClubRole() != null ? sc.getClubRole().getName() : null);
            return member;
        }).collect(Collectors.toList());
    }
}
