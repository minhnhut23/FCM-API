package com.project.fcm.conversation_service.dtos.responses;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

@Data
public class MessageResponse {
    private UUID conversationId;
    private UUID id;
    private UUID senderId;
    private String message;
    private LocalDateTime createdAt;
    private List<String> files;
}
