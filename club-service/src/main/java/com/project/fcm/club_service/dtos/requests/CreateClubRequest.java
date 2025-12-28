package com.project.fcm.club_service.dtos.requests;

import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateClubRequest {

    @NotBlank(message = "Club name must not be empty")
    @Size(max = 100, message = "Club name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Introduction must not be empty")
    private String introduction;

    @NotBlank(message = "Purpose must not be empty")
    private String purpose;

    private String rule; // rule text trực tiếp
    private String plan; // plan text trực tiếp

    @NotNull(message = "Avatar file is required")
    private MultipartFile avatarFile;

    @NotNull(message = "Signature file is required")
    private MultipartFile signatureFile;

    @NotBlank(message = "Member list JSON must not be empty")
    private String membersJson;

    private String reason;
}
