package com.project.fcm.notification_service.services.impls;

import com.project.fcm.notification_service.dtos.message.NotificationMessage;
import com.project.fcm.notification_service.dtos.response.NotificationResponse;
import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.models.User;
import com.project.fcm.notification_service.models.UserNotification;
import com.project.fcm.notification_service.repositories.NotificationRepository;
import com.project.fcm.notification_service.repositories.UserNotificationRepository;
import com.project.fcm.notification_service.services.NotificationService;
import com.project.fcm.notification_service.services.UserNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class NotificationServiceImplement implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserNotificationRepository userNotificationRepository;

    @Override
    public Notification addNotification(NotificationMessage message) {
        Notification noti = new Notification();
        noti.setTitle(message.getTitle());
        return notificationRepository.save(noti);
    }

    @Override
    public Page<NotificationResponse> findAllByCurrentUser(int page, int size, User user) {
        Pageable pageable = PageRequest.of(page, size);

        return userNotificationRepository
                .findByUserOrderByNotification_CreatedAtDesc(user, pageable)
                .map(un -> NotificationResponse.fromNotification(un.getNotification()));
    }
}
