package com.project.fcm.club_service.dtos.requests;

import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.MemberStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ClubRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Introduction is required")
    private String introduction;

    @NotNull(message = "Status is required")
    private ClubStatus status;

    @Min(value = 0, message = "Number of members must be >= 0")
    private int numberOfMember;

    @NotBlank(message = "Avatar URL is required")
    private String avatarURL;

    @NotBlank(message = "Background URL is required")
    private String backgroundURL;
}
