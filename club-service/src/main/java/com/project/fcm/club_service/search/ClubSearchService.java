package com.project.fcm.club_service.search;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.utils.mappers.ClubMapper;

import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ClubSearchService {
    private final ClubSearchRepository clubSearchRepository;
    private final ClubRepository clubRepository;

    private void syncDbToEsIfEmpty() {
        if (clubSearchRepository.count() == 0) {
            List<ClubSearchResponse> items = clubRepository
                    .findByStatus(ClubStatus.ACTIVE)
                    .stream()
                    .map(ClubMapper::toSearchResponse)
                    .collect(Collectors.toList());

            clubSearchRepository.saveAll(items);
        }
    }

    public List<ClubResponse> searchClubAsResponse(String keyword) {
        syncDbToEsIfEmpty();

        List<ClubSearchResponse> byName = clubSearchRepository.findByNameContainingIgnoreCase(keyword);
        List<ClubSearchResponse> byIntro = clubSearchRepository.findByIntroductionContainingIgnoreCase(keyword);

        List<ClubSearchResponse> merged = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        for (ClubSearchResponse c : byName)
            if (seen.add(c.getId()))
                merged.add(c);
        for (ClubSearchResponse c : byIntro)
            if (seen.add(c.getId()))
                merged.add(c);

        return merged.stream()
                .map(ClubMapper::fromSearchResponseToResponse)
                .toList();
    }

}