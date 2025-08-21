package com.project.fcm.club_service.dtos.requests;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class DeleteClubRequest {
    @NotNull
    private UUID clubId;

    private String reason; // optional
}
