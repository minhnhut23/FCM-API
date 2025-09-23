package com.project.fcm.club_service.dtos.responses;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

import com.project.fcm.club_service.models.enums.ClubStatus;

@Data
public class ClubInfoResponse {
    private UUID id;
    private String name;
    private String introduction;
    private String rule;
    private ClubStatus status;
    private int numberOfMember;
    private String avatarURL;
    private String backgroundURL;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}