package com.project.fcm.identity_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.project.fcm.identity_service.dtos.responses.EventStatisticsResponse;

import java.time.LocalDate;
import java.util.UUID;

@FeignClient(name = "event-service", url = "${event.service.url}")
public interface EventClient {

    @GetMapping("/events/statistics")
    EventStatisticsResponse getUserEventStatistics(
            @RequestParam UUID userId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate);
}
