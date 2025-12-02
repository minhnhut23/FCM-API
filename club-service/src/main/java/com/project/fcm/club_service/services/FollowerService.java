package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.responses.FollowerResponse;

import java.util.List;
import java.util.UUID;

public interface FollowerService {

    FollowerResponse followClub(UUID clubId);

    void unfollowClub(UUID clubId);

    List<FollowerResponse> getMyFollowedClubs();

    List<FollowerResponse> getFollowersByClub(UUID clubId);

    String getFollowStatus(UUID userId, UUID clubId);

}
