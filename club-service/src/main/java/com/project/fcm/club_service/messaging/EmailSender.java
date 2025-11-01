package com.project.fcm.club_service.messaging;

import com.project.fcm.club_service.configs.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailSender {
    private final RabbitTemplate rabbitTemplate;

    public void sendEmail(UUID userId, String subject, String templateName, Map<String, Object> variables) {


        rabbitTemplate.convertAndSend(RabbitMQConfig.QUEUE_EMAILS,
                new EmailMessage(userId, subject, templateName, variables));
    }
}
