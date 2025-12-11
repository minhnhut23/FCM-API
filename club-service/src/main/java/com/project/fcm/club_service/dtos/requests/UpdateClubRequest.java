package com.project.fcm.club_service.dtos.requests;

import org.springframework.web.multipart.MultipartFile;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class UpdateClubRequest {

    @NotBlank(message = "Club name must not be blank")
    @Size(max = 100, message = "Club name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Introduction must not be blank")
    private String introduction;

    private String rule;

    private MultipartFile avatarUrl;

    private MultipartFile backgroundUrl;
}
