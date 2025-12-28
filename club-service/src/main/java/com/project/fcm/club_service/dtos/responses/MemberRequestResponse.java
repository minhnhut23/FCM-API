package com.project.fcm.club_service.dtos.responses;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MemberRequestResponse {

    private UUID id;

    private UUID clubId;

    private UUID userId;
    private String userName;
    private String userCode;

    private String type; // JOIN | LEAVE
    private String status; // PENDING | APPROVED | REJECTED | CANCELED

    private String reason;

    private UUID processedBy;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
