package com.project.fcm.conversation_service.messaging;

import com.project.fcm.conversation_service.configs.RabbitMQConfig;
import com.project.fcm.conversation_service.dtos.request.CreateClubConversationRequest;
import com.project.fcm.conversation_service.dtos.request.UpdateConversationRequest;
import com.project.fcm.conversation_service.services.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConversationListener {
    private final ConversationService conversationService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_CREATE_CONVERSATION)
    public void handleCreateClubConversation(CreateClubConversationRequest message) {
        conversationService.createClubConversation(message);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_UPDATE_CONVERSATION)
    public void handleUpdateClubConversation(UpdateConversationRequest message) {
        conversationService.updateCLubConversation(message);
    }
}
