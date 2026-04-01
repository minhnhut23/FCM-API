package com.project.fcm.notification_service.utils.mappers;

import com.project.fcm.notification_service.dtos.responses.NotificationResponse;
import com.project.fcm.notification_service.models.Notification;
import com.project.fcm.notification_service.models.UserNotification;

public class NotificationMapper {
    public static NotificationResponse toNotification(Notification noti, UserNotification un){

        NotificationResponse res = new NotificationResponse();
        res.setNotiId(noti.getId());
        res.setTitle(noti.getTitle());
        res.setSendDate(noti.getCreatedAt());
        res.setRedirectURL(noti.getRedirectURL());
        res.setIsRead(un.getIsRead());

        return res;
    }
}
