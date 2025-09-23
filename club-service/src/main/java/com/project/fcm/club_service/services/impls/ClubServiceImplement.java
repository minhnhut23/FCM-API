package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.ClubInfoRequest;
import com.project.fcm.club_service.dtos.responses.ClubInfoResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.services.ClubService;
import com.project.fcm.club_service.utils.mappers.ClubMapper;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClubServiceImplement implements ClubService {

    private final ClubRepository clubRepository;

    @Override
    public Page<ClubInfoResponse> getAllClubs(Pageable pageable) {
        return clubRepository.findAll(pageable)
                .map(ClubMapper::toResponse);
    }

    @Override
    public ClubInfoResponse getClubById(UUID clubId) {
        return clubRepository.findById(clubId)
                .map(ClubMapper::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Club with ID " + clubId + " not found"));
    }

    @Override
    public ClubInfoResponse updateClub(UUID clubId, ClubInfoRequest updateInfo) {
        Club currentInfo = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("Club with ID " + clubId + " not found."));

        boolean isDuplicate = clubRepository.existsByNameIgnoreCaseAndIdNot(updateInfo.getName(), clubId);
        if (isDuplicate) {
            throw new IllegalArgumentException("Club name '" + updateInfo.getName() + "' already exists.");
        }

        return ClubMapper
                .toResponse(clubRepository.save(ClubMapper.updateClubFromRequest(currentInfo, updateInfo)));
    }

}
