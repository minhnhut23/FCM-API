package com.project.fcm.conversation_service.dtos.requests;

import lombok.Data;

import java.util.UUID;
import java.util.List;

@Data
public class CreateClubConversationRequest {
    private String conversationName;
    private String imageUrl;
    private List<UUID> users;
}
