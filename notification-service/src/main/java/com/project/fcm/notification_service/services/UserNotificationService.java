package com.project.fcm.notification_service.services;

import com.project.fcm.notification_service.dtos.response.NotificationResponse;
import com.project.fcm.notification_service.models.User;
import com.project.fcm.notification_service.models.UserNotification;

import java.util.UUID;

public interface UserNotificationService {
    UserNotification addUserNotification(UUID userId, UUID notificationId);
    NotificationResponse updateStatus(User user, UUID notiId);
}
