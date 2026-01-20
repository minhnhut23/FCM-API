package com.project.fcm.conversation_service.dtos.responses;

import com.project.fcm.conversation_service.models.enums.ConversationType;
import lombok.Data;

import java.util.UUID;
import java.util.List;

@Data
public class ConversationResponse {
    private UUID id;
    private String name;
    private String imageUrl;
    private ConversationType type;
    private List<UUID> userIds;
    private MessageResponse lastMessage;
    private long unreadCount;
    private String updateAction;
}
