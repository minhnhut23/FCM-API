package com.project.fcm.club_service.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateClubRequest {

    @NotBlank(message = "Club name is required")
    private String name;
    private String introduction;
    private String purpose;
    private String rule;
    private String plan;
    private String avatarUrl;
    private String backgroundUrl;
}
