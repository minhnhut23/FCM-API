package com.project.fcm.club_service.dtos.responses;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class UpdateMembersItemResponse {

    private UUID roleId;
    private String roleName;

    private UUID oldUserId;
    private String oldUserName;

    private UUID newUserId;
    private String newUserName;
}
