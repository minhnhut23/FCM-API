package com.project.fcm.club_service.dtos.requests;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class UpdateClubRequestDTO {
    private String name;
    private String introduction;
    private String rule;

    private MultipartFile avatarFile;
    private MultipartFile backgroundFile;
    private MultipartFile signatureFile;
}
