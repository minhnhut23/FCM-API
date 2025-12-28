package com.project.fcm.club_service.dtos.requests;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdateMembersItemRequest {

    @NotNull
    private UUID memberId;

    @NotNull
    private UUID roleId;
}
