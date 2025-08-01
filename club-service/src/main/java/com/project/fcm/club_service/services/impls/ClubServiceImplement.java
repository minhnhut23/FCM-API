// 📦 services/impls/ClubServiceImpl.java
package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.ClubRequest;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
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
    private final MemberRepository studentClubRepository;

    @Override
    public ClubResponse getClubIntroduction(UUID clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));
        return ClubMapper.toResponse(club);
    }

    public Page<ClubResponse> getAllClubs(Pageable pageable) {
        return clubRepository.findAll(pageable)
                .map(ClubMapper::toResponse);
    }

    // @Override
    // public ClubResponse getClubInternal(UUID clubId) {
    // Club club = clubRepository.findById(clubId)
    // .orElseThrow(() -> new RuntimeException("Club not found"));
    // return ClubMapper.toResponse(club);
    // }

    @Override
    public ClubResponse updateClub(UUID clubId, ClubRequest updated) {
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
    public List<ClubResponse> searchClubsByName(String keyword) {
        return clubRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(ClubMapper::toResponse)
                .collect(Collectors.toList());
    }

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
}
