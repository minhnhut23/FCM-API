package com.project.fcm.club_service.dtos.requests;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class UpdateMembersRequestDTO {

    // JSON string
    private String members;

    // file upload
    private MultipartFile signatureFile;
}
