package com.project.fcm.notification_service.dtos.response;

import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.models.UserNotification;
import jakarta.persistence.Column;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationResponse {

    private String title;

    private LocalDateTime sendDate;

    private Boolean isRead;

    private String redirectURL;

    public static NotificationResponse fromNotification(Notification noti, UserNotification un){

        NotificationResponse res = new NotificationResponse();
        res.setTitle(noti.getTitle());
        res.setSendDate(noti.getCreatedAt());
        res.setRedirectURL(noti.getRedirectURL());
        res.setIsRead(un.getIsRead());

        return res;
    }

}
