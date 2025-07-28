// 📦 services/ClubService.java
package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.ClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubMemberResponse;
import com.project.fcm.club_service.dtos.responses.ClubResponse;

import java.util.List;
import java.util.UUID;

public interface ClubService {
    ClubResponse getClubIntroduction(UUID clubId);
    List<ClubResponse> getAllClubs();
    ClubResponse getClubInternal(UUID clubId);
    ClubResponse updateClub(UUID clubId, ClubRequest updated);
    List<ClubResponse> searchClubsByName(String keyword);
     List<ClubMemberResponse> getMembersByClubId(UUID clubId);

}
