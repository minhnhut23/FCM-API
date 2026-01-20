package com.project.fcm.conversation_service.dtos.responses;

import com.project.fcm.conversation_service.models.enums.ClubStatus;
import lombok.Data;

import java.util.UUID;

@Data
public class ClubResponse {
    private UUID id;
    private String name;
    private String introduction;
    private String rule;
    private String avatarUrl;
    private String backgroundUrl;
    private ClubStatus status;
    private int numberOfMember;
}
