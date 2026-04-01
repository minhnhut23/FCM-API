package com.project.fcm.conversation_service.messaging;

import lombok.Data;

import java.util.UUID;

@Data
public class DeleteUserMessage {
    private String clubName;
    private UUID userId;
}
