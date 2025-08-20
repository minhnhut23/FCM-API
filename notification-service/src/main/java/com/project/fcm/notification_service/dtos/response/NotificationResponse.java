package com.project.fcm.notification_service.dtos.response;

import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.models.UserNotification;
import jakarta.persistence.Column;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class NotificationResponse {

    private UUID NotiId;

    private String title;

    private LocalDateTime sendDate;

    private Boolean isRead;

    private String redirectURL;

    public static NotificationResponse fromNotification(Notification noti, UserNotification un){

        NotificationResponse res = new NotificationResponse();
        res.setNotiId(noti.getId());
        res.setTitle(noti.getTitle());
        res.setSendDate(noti.getCreatedAt());
        res.setRedirectURL(noti.getRedirectURL());
        res.setIsRead(un.getIsRead());

        return res;
    }

}
