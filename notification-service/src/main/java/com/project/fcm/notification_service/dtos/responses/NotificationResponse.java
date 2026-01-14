package com.project.fcm.notification_service.dtos.responses;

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

}
