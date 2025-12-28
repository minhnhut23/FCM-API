package com.project.fcm.club_service.dtos.responses;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class UpdateMembersItemResponse {

    private UUID userId;
    private String userName;

    private UUID oldRoleId;
    private String oldRoleName;

    private UUID newRoleId;
    private String newRoleName;
}
