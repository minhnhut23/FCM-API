package com.project.fcm.club_service.dtos.responses;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class CreateClubResponse {
    private UUID id;
    private String name;
    private String introduction;
    private String purpose;
    private String rule;
    private String plan;
    private String avatarUrl;
    private String status;
    private UUID clubId;
}
