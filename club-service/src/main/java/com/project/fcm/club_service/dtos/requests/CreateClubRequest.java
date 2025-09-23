package com.project.fcm.club_service.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Data
public class CreateClubRequest {

    @NotBlank(message = "Club name is required")
    private String name;

    private String introduction;

    @NotNull(message = "Founder ID is required")
    private UUID founderId;

    @NotEmpty(message = "At least one file must be attached")
    private List<MultipartFile> files;
}
