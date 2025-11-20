package com.project.fcm.club_service.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
public class CreateConversationMessage {
    private String conversationName;
    private String imageUrl;
    private List<UUID> users;
}
