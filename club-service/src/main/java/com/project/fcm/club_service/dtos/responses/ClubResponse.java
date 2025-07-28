package com.project.fcm.club_service.dtos.responses;

import com.project.fcm.club_service.models.enums.ClubStatus;
import lombok.Data;

import java.time.LocalDateTime ;
import java.util.UUID;

@Data
public class ClubResponse {
    private UUID id;
    private String name;
    private String introduction;
    private ClubStatus status;
    private int numberOfMember;
    private String avatarURL;
    private String backgroundURL;
    private LocalDateTime  createdAt;
    private LocalDateTime  updatedAt;
}