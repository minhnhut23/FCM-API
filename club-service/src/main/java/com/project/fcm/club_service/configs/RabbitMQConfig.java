package com.project.fcm.club_service.configs;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String QUEUE_NOTIFICATIONS = "notifications";
    public static final String QUEUE_EMAILS = "emails";
    public static final String QUEUE_CREATE_CONVERSATION = "create-conversation";
    public static final String QUEUE_UPDATE_CONVERSATION = "update-conversation";
    public static final String QUEUE_ADD_USER_TO_CONVERSATION = "add-user-to-conversation";
    public static final String QUEUE_DELETE_USER_CONVERSATION = "delete-user-conversation";
    public static final String QUEUE_ADMIN_NOTIFICATIONS = "admin_notifications";


    @Bean
    public Queue notificationQueue() {
        return new Queue(QUEUE_NOTIFICATIONS, false);
    }

    @Bean
    public Queue adminNotificationQueue() {
        return new Queue(QUEUE_ADMIN_NOTIFICATIONS, false);
    }

    @Bean
    public Queue emailQueue() {
        return new Queue(QUEUE_EMAILS, false);
    }

    @Bean
    public Queue createConversationQueue() {
        return new Queue(QUEUE_CREATE_CONVERSATION, false);
    }

    @Bean
    public Queue updateConversationQueue() {
        return new Queue(QUEUE_UPDATE_CONVERSATION, false);
    }

    @Bean
    public Queue addUserToConversationQueue() {
        return new Queue(QUEUE_ADD_USER_TO_CONVERSATION, false);
    }

    @Bean
    public Queue deleteUserConversationQueue() {
        return new Queue(QUEUE_DELETE_USER_CONVERSATION, false);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
