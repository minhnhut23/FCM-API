package com.project.fcm.notification_service.services;

import com.project.fcm.notification_service.messaging.EmailMessage;

import java.util.Map;

public interface EmailService {
    void sendEmailFromTemplate(EmailMessage message);
}
