package com.project.fcm.event_service.messages;

import com.project.fcm.event_service.configs.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailSender {
    private final RabbitTemplate rabbitTemplate;

    public void sendEmail(UUID userId, UUID clubId, String subject, String templateName, Map<String, Object> variables) {

        rabbitTemplate.convertAndSend(RabbitMQConfig.QUEUE_EMAILS,
                new EmailMessage(userId, clubId, subject, templateName, variables));
    }
}
