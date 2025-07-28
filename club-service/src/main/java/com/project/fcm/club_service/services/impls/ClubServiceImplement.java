// 📦 services/impls/ClubServiceImpl.java
package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.ClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.services.ClubService;
import com.project.fcm.club_service.utils.ClubMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClubServiceImplement implements ClubService {

    private final ClubRepository clubRepository;

    @Override
    public ClubResponse getClubIntroduction(UUID clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));
        return ClubMapper.toResponse(club);
    }

    @Override
    public List<ClubResponse> getAllClubs() {
        return clubRepository.findAll()
                .stream()
                .map(ClubMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ClubResponse getClubInternal(UUID clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));
        return ClubMapper.toResponse(club);
    }

    @Override
    public ClubResponse updateClub(UUID clubId, ClubRequest updated) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));

       // ClubMapper.updateClubFromRequest(club, updated);

        club.setName(updated.getName());
        club.setIntroduction(updated.getIntroduction());
        club.setStatus(updated.getStatus());
        club.setNumberOfMember(updated.getNumberOfMember());
        club.setAvatarURL(updated.getAvatarURL());
        club.setBackgroundURL(updated.getBackgroundURL());

        return ClubMapper.toResponse(clubRepository.save(club));
    }

    @Override
    public List<ClubResponse> searchClubsByName(String keyword) {
        return clubRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(ClubMapper::toResponse)
                .collect(Collectors.toList());
    }
    
}
