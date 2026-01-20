package com.project.fcm.conversation_service.dtos.requests;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class CreateConversationRequest {
    private String conversationName;
    private MultipartFile image;
    private String jsonUsers;
}
