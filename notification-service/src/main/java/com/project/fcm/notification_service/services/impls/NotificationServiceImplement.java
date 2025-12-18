package com.project.fcm.notification_service.services.impls;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.fcm.notification_service.messaging.NotificationMessage;
import com.project.fcm.notification_service.dtos.response.NotificationResponse;
import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.models.UserNotification;
import com.project.fcm.notification_service.repositories.NotificationRepository;
import com.project.fcm.notification_service.repositories.UserNotificationRepository;
import com.project.fcm.notification_service.services.NotificationService;
import com.project.fcm.notification_service.utils.NotificationUtil;
import com.project.fcm.notification_service.utils.mappers.NotificationMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationServiceImplement implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserNotificationRepository userNotificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public Notification addNotification(NotificationMessage message) {
        Notification noti = new Notification();
        noti.setTitle(message.getTitle());

        if (NotificationUtil.isValidRedirectUrl(message.getRedirectURL())) {
            noti.setRedirectURL(message.getRedirectURL());
        }

        notificationRepository.save(noti);

        UserNotification un = new UserNotification();

        un.setUserId(message.getUserId());
        un.setNotification(noti);
        un.setIsRead(false);

        NotificationResponse res =  NotificationMapper.toNotification(un.getNotification(), un);

        userNotificationRepository.save(un);

        messagingTemplate.convertAndSendToUser(
                message.getUserId().toString(),
                "/queue/notifications",
                res
        );

//        messagingTemplate.convertAndSend("/topic/notifications", res);
//
//        messagingTemplate.convertAndSend(
//                "/topic/notifications",
//                "TEST_SUCCESS_AT_" + System.currentTimeMillis() // Chỉ gửi chuỗi đơn giản
//        );

        return noti;
    }

    @Override
    public Page<NotificationResponse> findAllByCurrentUser(int page, int size, UUID userId) {
        Pageable pageable = PageRequest.of(page, size);
        Page<UserNotification> notifications = userNotificationRepository
                .findByUserIdOrderByNotification_CreatedAtDesc(userId, pageable);

        return notifications
                .map(un -> NotificationMapper.toNotification(un.getNotification(), un));
    }

    @Override
    @Transactional
    public NotificationResponse updateStatus(UUID userId, UUID notiId) {

        Notification notification = notificationRepository.findById(notiId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        UserNotification un = userNotificationRepository.findByUserIdAndNotification(userId, notification)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        un.setIsRead(true);
        userNotificationRepository.save(un);
        return NotificationMapper.toNotification(notification, un);
    }
}
