package com.project.fcm.conversation_service.services;

import com.project.fcm.conversation_service.dtos.request.AddUserRequest;
import com.project.fcm.conversation_service.dtos.request.CreateClubConversationRequest;
import com.project.fcm.conversation_service.dtos.request.CreateConversationRequest;
import com.project.fcm.conversation_service.dtos.request.UpdateConversationRequest;
import com.project.fcm.conversation_service.dtos.response.ConversationResponse;

import java.util.List;
import java.util.UUID;

public interface ConversationService {
    List<ConversationResponse> getConversationListByUserId(UUID userId);
    ConversationResponse getById(UUID id, UUID userId);
    ConversationResponse createConversation(CreateConversationRequest request, UUID userId);
    void addUserToConversation(AddUserRequest request, UUID userId);
    void createClubConversation(CreateClubConversationRequest request);
    void updateCLubConversation(UpdateConversationRequest request);
}
