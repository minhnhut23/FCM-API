package com.project.fcm.notification_service.messaging;

import com.project.fcm.notification_service.configs.RabbitMQConfig;
import com.project.fcm.notification_service.services.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailListener {
    private final EmailService emailService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_EMAILS)
    public void handleEmailMessage(EmailMessage message) {
        emailService.sendEmailFromTemplate(message);
    }
}
