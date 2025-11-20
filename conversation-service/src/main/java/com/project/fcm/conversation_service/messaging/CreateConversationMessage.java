package com.project.fcm.conversation_service.messaging;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CreateConversationMessage {
    private String conversationName;
    private String imageUrl;
    private List<UUID> users;
}
