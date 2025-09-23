// 📦 services/ClubService.java
package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.ClubInfoRequest;
import com.project.fcm.club_service.dtos.responses.ClubInfoResponse;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClubService {
    ClubInfoResponse getClubById(UUID clubId);

    Page<ClubInfoResponse> getAllClubs(Pageable pageable);

    ClubInfoResponse updateClub(UUID clubId, ClubInfoRequest updated);

}
