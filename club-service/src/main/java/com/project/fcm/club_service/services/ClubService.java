// 📦 services/ClubService.java
package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.UpdateClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ClubService {

    // ==================== Club Management ====================
    ClubResponse getClubById(UUID clubId);

    Page<ClubResponse> getAllClubs(Pageable pageable, String keyword);

    ClubResponse updateClub(UUID clubId, UpdateClubRequest updated);

    ClubResponse deleteClub(UUID clubId);

    List<ClubResponse> getMyClubs();

    List<ClubResponse> getManagedClubs();

    List<ClubResponse> getFollowedClubs();

    ClubResponse getClubByName(String name);

    List<ClubResponse> searchClub(String keyword);

}
