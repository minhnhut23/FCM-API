package com.project.fcm.notification_service.dtos.response;

import com.project.fcm.notification_service.models.Notification;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationResponse {

    private String title;

    private LocalDateTime sendDate;

    public static NotificationResponse fromNotification(Notification noti){

        NotificationResponse res = new NotificationResponse();
        res.setTitle(noti.getTitle());
        res.setSendDate(noti.getCreatedAt());

        return res;
    }

}
