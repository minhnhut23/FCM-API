package com.project.fcm.notification_service.services.impls;

import com.project.fcm.notification_service.dtos.message.NotificationMessage;
import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.repositories.NotificationRepository;
import com.project.fcm.notification_service.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImplement implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    public Notification saveNotification(NotificationMessage message) {
        Notification noti = new Notification();
        noti.setTitle(message.getTitle());
        return notificationRepository.save(noti);
    }
}
