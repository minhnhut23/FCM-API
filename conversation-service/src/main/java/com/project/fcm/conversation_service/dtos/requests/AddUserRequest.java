package com.project.fcm.conversation_service.dtos.requests;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class AddUserRequest {
    private UUID conversationId;
    private List<UUID> users;
}
