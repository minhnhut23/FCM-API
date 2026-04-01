package com.project.fcm.notification_service.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.project.fcm.notification_service.messaging.EmailMessage;

import java.util.Map;
import java.util.UUID;

public interface EmailService {
    void sendEmailFromTemplate(EmailMessage message);
    void sendOtp(UUID userId);
    void verifyOtp(UUID userId, String inputOtp);
}
