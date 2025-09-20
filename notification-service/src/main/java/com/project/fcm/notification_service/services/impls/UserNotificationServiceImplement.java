package com.project.fcm.notification_service.services.impls;

import com.project.fcm.notification_service.dtos.response.NotificationResponse;
import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.models.User;
import com.project.fcm.notification_service.models.UserNotification;
import com.project.fcm.notification_service.repositories.NotificationRepository;
import com.project.fcm.notification_service.repositories.UserNotificationRepository;
import com.project.fcm.notification_service.repositories.UserRepository;
import com.project.fcm.notification_service.services.UserNotificationService;
import com.project.fcm.notification_service.utils.mappers.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserNotificationServiceImplement implements UserNotificationService {

    private final UserNotificationRepository userNotificationRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    @Override
    public UserNotification addUserNotification(UUID userId, UUID notificationId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + notificationId));

        UserNotification un = new UserNotification();

        un.setUser(user);
        un.setNotification(notification);
        un.setIsRead(false);
        return userNotificationRepository.save(un);
    }

    @Override
    public NotificationResponse updateStatus(User user, UUID notiId) {

        Notification notification = notificationRepository.findById(notiId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        UserNotification un = userNotificationRepository.findByUserAndNotification(user, notification)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        un.setIsRead(true);
        userNotificationRepository.save(un);
        return NotificationMapper.toNotification(notification, un);
    }
}
