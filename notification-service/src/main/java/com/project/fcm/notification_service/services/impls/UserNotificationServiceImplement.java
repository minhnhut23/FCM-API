package com.project.fcm.notification_service.services.impls;

import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.models.User;
import com.project.fcm.notification_service.models.UserNotification;
import com.project.fcm.notification_service.repositories.NotificationRepository;
import com.project.fcm.notification_service.repositories.UserNotificationRepository;
import com.project.fcm.notification_service.repositories.UserRepository;
import com.project.fcm.notification_service.services.UserNotificationService;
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
    public UserNotification mapNotificationToUser(UUID userId, UUID notificationId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + notificationId));

        UserNotification un = new UserNotification();

        un.setUser(user);
        un.setNotification(notification);
        return userNotificationRepository.save(un);
    }
}
