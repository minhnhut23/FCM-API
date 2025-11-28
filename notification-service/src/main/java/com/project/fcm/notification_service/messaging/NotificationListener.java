package com.project.fcm.notification_service.messaging;

import com.project.fcm.notification_service.clients.UserClient;
import com.project.fcm.notification_service.configs.RabbitMQConfig;
import com.project.fcm.notification_service.dtos.response.UserResponse;
import com.project.fcm.notification_service.services.NotificationService;
import com.project.fcm.notification_service.services.UserNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationListener {

    private final NotificationService notificationService;
    private final UserNotificationService userNotificationService;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserClient userClient;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICATIONS)
    public void handleNotification(NotificationMessage message) {
        notificationService.addNotification(message);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICATIONS)
    public void handleAdminNotification(AdminNotificationMessage message) {

        UserResponse user = userClient.getUserByEmail("minhnhut23.work@gmail.com");

        notificationService.addNotification(new NotificationMessage(user.getId(),
                message.getTitle(),
                message.getRedirectURL()));
    }
}