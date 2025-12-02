package com.project.fcm.club_service.dtos.responses;

import com.project.fcm.club_service.models.enums.ClubStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClubResponse {
    private UUID id;
    private String name;
    private String introduction;
    private String avatarUrl;
    private String backgroundUrl;
    private ClubStatus status;
    private int numberOfMember;
    private int numberOfFollowers;
    private LocalDateTime createdAt;
    private String joinedStatus;
    private String followedStatus;
}
