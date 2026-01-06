package com.project.fcm.notification_service.messaging;

import com.project.fcm.notification_service.clients.UserClient;
import com.project.fcm.notification_service.configs.RabbitMQConfig;
import com.project.fcm.notification_service.dtos.responses.UserResponse;
import com.project.fcm.notification_service.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationListener {

    private final NotificationService notificationService;
    private final UserClient userClient;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICATIONS)
    public void handleNotification(NotificationMessage message) {
        notificationService.addNotification(message);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_ADMIN_NOTIFICATIONS)
    public void handleAdminNotification(AdminNotificationMessage message) {

        int page = 0;
        int size = 50;
        Page<UserResponse> response;

        do {
            response = userClient.getAdminUsers(page, size, "admin");

            response.getContent().forEach(user -> {
                notificationService.addNotification(
                        new NotificationMessage(
                                user.getId(),
                                message.getTitle(),
                                message.getRedirectURL()
                        )
                );
            });

            page++;
        } while (response.hasNext());
    }
}