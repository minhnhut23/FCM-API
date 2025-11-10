package com.project.fcm.club_service.dtos.requests;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class CreateClubRequest {

    private String name;
    private String introduction;
    private String purpose;
    private String rule;
    private String plan;

    private MultipartFile avatarFile;
    private MultipartFile backgroundFile;

    private String membersJson;;
    private MultipartFile[] files;
    private MultipartFile signature;
}
