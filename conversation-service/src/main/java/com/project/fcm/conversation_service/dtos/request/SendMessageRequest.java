package com.project.fcm.conversation_service.dtos.request;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class SendMessageRequest {

    private String message;

    private List<MultipartFile> files;
}
