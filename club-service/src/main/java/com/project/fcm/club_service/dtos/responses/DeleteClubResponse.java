package com.project.fcm.club_service.dtos.responses;

import com.project.fcm.club_service.models.enums.DeleteClubStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class DeleteClubResponse {
    private UUID id;
    private UUID clubId;
    private String clubName;
    private UUID requesterId;
    private String requesterName;
    private DeleteClubStatus status;
    private String reason;
    private LocalDateTime createdAt;
}
