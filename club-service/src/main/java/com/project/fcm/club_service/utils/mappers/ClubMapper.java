package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.search.ClubSearchResponse;

public class ClubMapper {

    public static ClubResponse toResponse(Club club) {
        if (club == null)
            return null;

        return ClubResponse.builder()
                .id(club.getId())
                .name(club.getName())
                .introduction(club.getIntroduction())
                .status(club.getStatus().name())
                .avatarUrl(club.getAvatarUrl())
                .backgroundUrl(club.getBackgroundUrl())
                .createdAt(club.getCreatedAt())
                .rule(club.getRule())
                .numberOfMember(club.getMembers() != null ? club.getMembers().size() : 0)
                .numberOfFollowers(club.getFollowers() != null ? club.getFollowers().size() : 0)
                .build();
    }

    public static ClubSearchResponse toSearchResponse(Club club) {
        if (club == null)
            return null;

        return ClubSearchResponse.builder()
                .id(club.getId())
                .name(club.getName())
                .introduction(club.getIntroduction())
                .avatarUrl(club.getAvatarUrl())
                .backgroundUrl(club.getBackgroundUrl())
                .build();
    }

    public static ClubResponse fromSearchResponseToResponse(ClubSearchResponse search) {
        ClubResponse res = new ClubResponse();
        res.setId(search.getId());
        res.setName(search.getName());
        res.setIntroduction(search.getIntroduction());
        res.setAvatarUrl(search.getAvatarUrl());
        res.setBackgroundUrl(search.getBackgroundUrl());
        return res;
    }
}