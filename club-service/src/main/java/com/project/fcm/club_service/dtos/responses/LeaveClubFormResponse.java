package com.project.fcm.club_service.dtos.responses;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

import com.project.fcm.club_service.models.enums.LeaveClubStatus;

@Data
public class LeaveClubFormResponse {
    private UUID id;
    private UUID memberId;
    private UUID clubId;
    private String reason;
    private LeaveClubStatus status;
    private UUID processedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
