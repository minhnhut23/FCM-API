package com.project.fcm.notification_service.services;

import com.project.fcm.notification_service.models.UserNotification;

import java.util.UUID;

public interface UserNotificationService {
    UserNotification mapNotificationToUser(UUID userId, UUID notificationId);
}
