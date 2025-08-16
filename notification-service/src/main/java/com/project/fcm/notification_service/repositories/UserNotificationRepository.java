package com.project.fcm.notification_service.repositories;

import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.models.User;
import com.project.fcm.notification_service.models.UserNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserNotificationRepository extends JpaRepository<UserNotification, UUID> {
    Page<UserNotification> findByUserOrderByNotification_CreatedAtDesc(User user, Pageable pageable);

    Optional<UserNotification> findByUserAndNotification(User user, Notification notification);
}
