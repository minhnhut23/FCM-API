package com.project.fcm.conversation_service.dtos.request;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Data
public class CreateConversationRequest {
    private String conversationName;
    private MultipartFile image;
    private String jsonUsers;
}
