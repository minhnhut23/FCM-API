package com.project.fcm.form_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.project.fcm.form_service.dtos.responses.EventClientRespone;

import java.util.UUID;

@FeignClient(name = "event-service", url = "${event.service.url}")
public interface EventClient {

    @GetMapping("/events/{eventId}")
    EventClientRespone getEventById(@PathVariable UUID eventId);
}
