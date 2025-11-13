package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.ClubRoleResponse;
import com.project.fcm.club_service.models.ClubRole;

public class ClubRoleMapper {

    public static ClubRoleResponse toResponse(ClubRole role) {
        if (role == null)
            return null;
        return ClubRoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .createdAt(role.getCreatedAt())
                .updatedAt(role.getUpdatedAt())
                .build();
    }
}
