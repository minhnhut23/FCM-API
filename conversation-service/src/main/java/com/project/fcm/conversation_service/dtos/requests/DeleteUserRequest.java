package com.project.fcm.conversation_service.dtos.requests;

import lombok.Data;

import java.util.UUID;

@Data
public class DeleteUserRequest {
    private UUID conversationId;
    private UUID userId;
}
