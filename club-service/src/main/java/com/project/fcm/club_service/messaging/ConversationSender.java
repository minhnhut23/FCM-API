package com.project.fcm.club_service.messaging;

import com.project.fcm.club_service.configs.RabbitMQConfig;
import com.project.fcm.club_service.dtos.requests.CreateClubConversationRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationSender {

    private final RabbitTemplate rabbitTemplate;

    public void sendCreateConversationRequest(String conversationName, String imageUrl, String type, List<UUID> users) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.QUEUE_CREATE_CONVERSATION,
                new CreateClubConversationRequest(conversationName, imageUrl, type, users)
        );
    }

}
