package com.project.fcm.club_service.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data

public class UpdateClubRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Introduction is required")
    private String introduction;

    @NotBlank(message = "Rule is required")
    private String rule;

    @NotBlank(message = "Avatar URL is required")
    private String avatarURL;

    @NotBlank(message = "Background URL is required")
    private String backgroundURL;
}
