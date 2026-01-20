package com.project.fcm.conversation_service.services;

import com.project.fcm.conversation_service.dtos.requests.*;
import com.project.fcm.conversation_service.dtos.responses.ConversationResponse;
import com.project.fcm.conversation_service.messaging.AddUserMessage;
import com.project.fcm.conversation_service.messaging.CreateConversationMessage;
import com.project.fcm.conversation_service.messaging.DeleteUserMessage;

import java.util.List;
import java.util.UUID;

public interface ConversationService {
    List<ConversationResponse> getConversationListByUserId(UUID userId);

    ConversationResponse getById(UUID id, UUID userId);

    ConversationResponse createConversationByAdmin(CreateConversationRequest request, UUID userId);

    void addUserToConversation(AddUserRequest request, UUID userId);

    void createClubConversation(CreateConversationMessage request);

    void updateCLubConversation(UpdateClubConversationRequest request);

    void addUser(AddUserMessage request);

    void deleteUserFromConversation(DeleteUserMessage request);

    void deleteUserConversation(DeleteUserRequest request, UUID userId);

    void deleteConversation(UUID conversationId, UUID userId);

    ConversationResponse updateConversation(UpdateConversationRequest request, UUID userId);

    List<ConversationResponse> searchConversation(String keyword, UUID userId);

    void markAsRead(UUID conversationId, UUID userId);
}
