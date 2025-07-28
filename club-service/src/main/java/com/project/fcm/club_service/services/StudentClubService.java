package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.responses.ClubMemberResponse;

import java.util.List;
import java.util.UUID;

public interface StudentClubService {
    List<ClubMemberResponse> getMembersByClubId(UUID clubId);
}
