package com.project.fcm.conversation_service.dtos.requests;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Data
public class UpdateConversationRequest {
    private UUID conversationId;
    private String conversationName;
    private MultipartFile image;
}
