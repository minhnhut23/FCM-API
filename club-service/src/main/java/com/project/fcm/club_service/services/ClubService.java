// 📦 services/ClubService.java
package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.UpdateClubRequestDTO;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ClubService {

    // ==================== Club Management ====================
    ClubResponse getClubById(UUID clubId);

    Page<ClubResponse> getAllClubs(Pageable pageable, String keyword);

    ClubResponse deleteClub(UUID clubId);

    ClubResponse updateBackground(UUID clubId, MultipartFile backgroundFile);

    List<ClubResponse> getClubsByUserId(UUID userId);

    List<ClubResponse> getMyClubs();

    List<ClubResponse> getManagedClubs();

    List<ClubResponse> getFollowedClubs();

    ClubResponse getClubByName(String name);

    List<ClubResponse> searchClub(String keyword);

}
