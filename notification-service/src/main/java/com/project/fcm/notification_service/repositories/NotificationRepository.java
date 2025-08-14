package com.project.fcm.notification_service.repositories;

import com.project.fcm.notification_service.models.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
}
