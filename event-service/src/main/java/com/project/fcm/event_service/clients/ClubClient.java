package com.project.fcm.event_service.clients;

import com.project.fcm.event_service.configs.NoAuthFeignConfig;
import com.project.fcm.event_service.dtos.responses.ClubResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "club-service-noauth", url = "${club.service.url}", configuration = NoAuthFeignConfig.class)
public interface ClubClient {
    @GetMapping("/clubs/name/{name}")
    ClubResponse getClubByName(@PathVariable String name);

    @GetMapping("/clubs/{clubId}/members/is-president/{userId}")
    boolean isPresidentOfClub(
            @PathVariable("clubId") UUID clubId,
            @PathVariable("userId") UUID userId);

}
