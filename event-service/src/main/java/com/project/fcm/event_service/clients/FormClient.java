package com.project.fcm.event_service.clients;

import com.project.fcm.event_service.configs.AuthFeignConfig;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.UUID;

@FeignClient(name = "form-service", url = "${form.service.url}", configuration = AuthFeignConfig.class)
public interface FormClient {
    @PostMapping("/forms/events/{eventId}/feedback")
    void createEventFeedbackForm(@PathVariable UUID eventId);
}
