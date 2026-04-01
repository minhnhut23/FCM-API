package com.project.fcm.club_service.dtos.responses;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class GetVoteResponse {
    private UUID id;
    private String name;
    private LocalDateTime CreatedAt;
    private Boolean isActive;
}
