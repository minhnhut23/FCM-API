package com.project.fcm.club_service.dtos.responses;

import lombok.Data;
import lombok.Builder;

@Data
@Builder

public class DocumentResponse {
    private String fileName;
    private String fileURL;
    private String fileType;
    private String type;
}
