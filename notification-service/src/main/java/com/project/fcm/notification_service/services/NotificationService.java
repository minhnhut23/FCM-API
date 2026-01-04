package com.project.fcm.notification_service.services;

import com.project.fcm.notification_service.messaging.NotificationMessage;
import com.project.fcm.notification_service.dtos.responses.NotificationResponse;
import com.project.fcm.notification_service.models.Notification;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface NotificationService {
    Notification addNotification(NotificationMessage message);

    Page<NotificationResponse> findAllByCurrentUser(int page, int size, UUID userId);

    NotificationResponse updateStatus(UUID userId, UUID notiId);

}
