package com.project.fcm.club_service.dtos.requests;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data

public class UpdateClubRequest {

    private String name;

    private String introduction;

    private String rule;

    private MultipartFile avatarUrl;

    private MultipartFile backgroundUrl;
}
