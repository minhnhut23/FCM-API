package com.project.fcm.conversation_service.messaging;

import com.project.fcm.conversation_service.configs.RabbitMQConfig;
import com.project.fcm.conversation_service.dtos.requests.UpdateClubConversationRequest;
import com.project.fcm.conversation_service.services.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConversationListener {
    private final ConversationService conversationService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_CREATE_CONVERSATION)
    public void handleCreateClubConversation(CreateConversationMessage message) {
        conversationService.createClubConversation(message);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_UPDATE_CONVERSATION)
    public void handleUpdateClubConversation(UpdateClubConversationRequest message) {
        conversationService.updateCLubConversation(message);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_ADD_USER_TO_CONVERSATION)
    public void handleAddUserToConversation(AddUserMessage message) {
        conversationService.addUser(message);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_DELETE_USER_CONVERSATION)
    public void handleDeleteUserConversation(DeleteUserMessage message) {
        conversationService.deleteUserFromConversation(message);
    }
}
