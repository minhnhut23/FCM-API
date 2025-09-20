package com.project.fcm.notification_service.messaging;

import com.project.fcm.notification_service.configs.RabbitMQConfig;
import com.project.fcm.notification_service.dtos.response.NotificationResponse;
import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.models.UserNotification;
import com.project.fcm.notification_service.services.NotificationService;
import com.project.fcm.notification_service.services.UserNotificationService;
import com.project.fcm.notification_service.utils.mappers.NotificationMapper;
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


    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICATIONS)
    public void handleNotification(NotificationMessage message) {
        Notification noti = notificationService.addNotification(message);
        UserNotification un = userNotificationService.addUserNotification(message.getUserId(), noti.getId());
        NotificationResponse res =  NotificationMapper.toNotification(noti, un);

        messagingTemplate.convertAndSendToUser(
                message.getUserId().toString(),
                "/queue/notifications",
                res
        );
    }
}
