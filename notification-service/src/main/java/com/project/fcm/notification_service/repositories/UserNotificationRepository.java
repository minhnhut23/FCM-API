package com.project.fcm.notification_service.repositories;

import com.project.fcm.notification_service.models.UserNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserNotificationRepository extends JpaRepository<UserNotification, UUID> {
}
