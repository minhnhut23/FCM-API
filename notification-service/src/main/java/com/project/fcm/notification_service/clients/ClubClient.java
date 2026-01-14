package com.project.fcm.notification_service.clients;

import com.project.fcm.notification_service.dtos.responses.ClubResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "club-service", url = "${club.service.url}")
public interface ClubClient {
    @GetMapping("/clubs/{id}")
    ClubResponse getClubDetail(@PathVariable UUID id);

}
