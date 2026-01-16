package com.project.fcm.club_service.dtos.requests;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMembersItemDTO {

    @NotNull
    private UUID roleId;

    private UUID oldMemberId;

    private UUID newMemberId;
}
