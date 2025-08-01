// 📦 services/ClubService.java
package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.ClubRequest;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.ClubResponse;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClubService {
    ClubResponse getClubIntroduction(UUID clubId);

    Page<ClubResponse> getAllClubs(Pageable pageable);

    // ClubResponse getClubInternal(UUID clubId);
    ClubResponse updateClub(UUID clubId, ClubRequest updated);

    List<ClubResponse> searchClubsByName(String keyword);

    List<MemberResponse> getMembersByClubId(UUID clubId);

}
