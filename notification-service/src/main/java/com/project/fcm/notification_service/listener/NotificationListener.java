package com.project.fcm.notification_service.listener;

import com.project.fcm.notification_service.configs.RabbitMQConfig;
import com.project.fcm.notification_service.dtos.message.NotificationMessage;
import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.services.NotificationService;
import com.project.fcm.notification_service.services.UserNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationListener {

    private final NotificationService notificationService;
    private final UserNotificationService userNotificationService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICATIONS)
    public void handleNotification(NotificationMessage message) {
        Notification noti = notificationService.saveNotification(message);
        userNotificationService.mapNotificationToUser(message.getUserId(), noti.getId());
    }
}
