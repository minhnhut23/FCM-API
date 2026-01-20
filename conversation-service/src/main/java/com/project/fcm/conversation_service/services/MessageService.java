package com.project.fcm.conversation_service.services;

import com.project.fcm.conversation_service.dtos.requests.SendMessageRequest;
import com.project.fcm.conversation_service.dtos.responses.MessageResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface MessageService {
    Page<MessageResponse> getMessage(int page, int size, UUID conversationId, UUID userId);
    void sendMessage(SendMessageRequest request, UUID conversationId, UUID userId);
}
