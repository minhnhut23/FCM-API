package com.project.fcm.conversation_service.messaging;

import com.project.fcm.conversation_service.configs.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationSender {

    private final RabbitTemplate rabbitTemplate;

    public void sendNotification(UUID userId, String message, String redirectURL) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.QUEUE_NOTIFICATIONS,
                new NotificationMessage(userId, message, redirectURL)
        );
    }
}
