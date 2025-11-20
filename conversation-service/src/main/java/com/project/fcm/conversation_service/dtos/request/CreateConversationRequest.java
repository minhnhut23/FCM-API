package com.project.fcm.conversation_service.dtos.request;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CreateConversationRequest {
    private String conversationName;
    private String imageUrl;
    private List<UUID> users;
}
