package com.project.fcm.notification_service.services;

import com.project.fcm.notification_service.dtos.message.NotificationMessage;
import com.project.fcm.notification_service.models.Notification;

public interface NotificationService {
    Notification saveNotification(NotificationMessage message);
}
