package com.project.fcm.conversation_service.dtos.request;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class DeleteUserRequest {
    private UUID conversationId;
    private UUID userId;
}
