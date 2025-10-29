package com.project.fcm.notification_service.services;

import java.util.Map;

public interface EmailService {
    void sendEmailFromTemplate(String toEmail, String subject, String templateName, Map<String, Object> variables);
}
