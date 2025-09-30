package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.responses.ClubFollowResponse;

import java.util.List;
import java.util.UUID;

public interface ClubFollowService {

    ClubFollowResponse followClub(UUID clubId);

    void unfollowClub(UUID clubId);

    List<ClubFollowResponse> getMyFollowedClubs();

    List<ClubFollowResponse> getFollowersByClub(UUID clubId);

    // boolean isFollowed(UUID clubId);
}
