package com.project.fcm.club_service.dtos.requests;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class CreateClubRequest {
    private String name;
    private String introduction;
    private String purpose;
    private String ruleText;

    private MultipartFile avatarFile;
    private MultipartFile ruleFile; // file riêng
    private MultipartFile planFile; // file riêng
    private MultipartFile signatureFile; // file riêng

    private String membersJson;
}
