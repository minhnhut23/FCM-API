package com.project.fcm.notification_service.services;

import java.util.UUID;

public interface UserNotificationService {
    void addUserNotification(UUID userId, UUID notificationId);
}
