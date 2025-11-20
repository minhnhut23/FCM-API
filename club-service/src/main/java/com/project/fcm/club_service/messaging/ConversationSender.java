package com.project.fcm.club_service.messaging;

import com.project.fcm.club_service.configs.RabbitMQConfig;
import com.project.fcm.club_service.dtos.requests.UpdateConversationRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationSender {

    private final RabbitTemplate rabbitTemplate;

    public void sendCreateConversationRequest(String conversationName, String imageUrl, List<UUID> users) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.QUEUE_CREATE_CONVERSATION,
                new CreateConversationMessage(conversationName, imageUrl, users)
        );
    }

    public void sendUpdateConversationRequest(String oldClubName, String conversationName, String imageUrl) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.QUEUE_UPDATE_CONVERSATION,
                new UpdateConversationRequest(oldClubName, conversationName, imageUrl)
        );
    }

    public void sendAddUserToConversation(String clubName, UUID userId) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.QUEUE_ADD_USER_TO_CONVERSATION,
                new AddUserMessage(clubName, userId)
        );
    }

    public void sendDeleteUserConversation(String clubName, UUID userId) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.QUEUE_DELETE_USER_CONVERSATION,
                new DeleteUserMessage(clubName, userId)
        );
    }

}
