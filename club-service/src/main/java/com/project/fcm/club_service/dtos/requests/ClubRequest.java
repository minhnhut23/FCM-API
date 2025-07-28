package com.project.fcm.club_service.dtos.requests;

import com.project.fcm.club_service.models.enums.ClubStatus;
import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class ClubRequest {

    @NotBlank(message = "Club name is required")
    @Size(max = 255, message = "Club name must be less than 255 characters")
    private String name;

    @NotBlank(message = "Introduction is required")
    private String introduction;

    @NotNull(message = "Status is required")
    private ClubStatus status;

    @Min(value = 0, message = "Number of members must be non-negative")
    private int numberOfMember;

    @NotBlank(message = "Avatar URL is required")
    private String avatarURL;

    @NotBlank(message = "Background URL is required")
    private String backgroundURL;
}
