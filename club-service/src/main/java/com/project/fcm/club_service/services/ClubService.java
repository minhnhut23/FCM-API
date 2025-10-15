// 📦 services/ClubService.java
package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.UpdateClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubResponse;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClubService {
    ClubResponse getClubById(UUID clubId);

    Page<ClubResponse> getAllClubs(Pageable pageable);

    ClubResponse updateClub(UUID clubId, UpdateClubRequest updated);

    ClubResponse getClubByName(String name);
}
