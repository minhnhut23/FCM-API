// 📦 services/ClubService.java
package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.ClubInfoRequest;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.ClubInfoResponse;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClubService {
    ClubInfoResponse getClubIntroduction(UUID clubId);

    Page<ClubInfoResponse> getAllClubs(Pageable pageable);

    // ClubResponse getClubInternal(UUID clubId);
    ClubInfoResponse updateClub(UUID clubId, ClubInfoRequest updated);

    List<ClubInfoResponse> searchClubsByName(String keyword);

    List<MemberResponse> getMembersByClubId(UUID clubId);

}
