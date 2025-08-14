package com.project.fcm.notification_service.services;

import com.project.fcm.notification_service.dtos.message.NotificationMessage;
import com.project.fcm.notification_service.dtos.response.NotificationResponse;
import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.models.User;
import org.springframework.data.domain.Page;

public interface NotificationService {
    Notification addNotification(NotificationMessage message);

    Page<NotificationResponse> findAllByCurrentUser(int page, int size, User user);
}
