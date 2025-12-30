package com.project.fcm.event_service.messages;

import com.project.fcm.event_service.configs.RabbitMQConfig;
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

    public void sendNotificationToAdmin(String message, String redirectURL) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.QUEUE_ADMIN_NOTIFICATIONS,
                new AdminNotificationMessage(message, redirectURL)
        );
    }
}
