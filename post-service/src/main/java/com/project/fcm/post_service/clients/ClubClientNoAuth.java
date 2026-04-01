package com.project.fcm.post_service.clients;

import com.project.fcm.post_service.configs.NoAuthFeignConfig;
import com.project.fcm.post_service.dtos.responses.ClubResponse;
import com.project.fcm.post_service.dtos.responses.MemberResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(
        name = "club-service-noauth",
        url = "${club.service.url}",
        configuration = NoAuthFeignConfig.class
)
public interface ClubClientNoAuth {
    @GetMapping("/clubs/name/{name}")
    ClubResponse getClubByName(@PathVariable String name);

    @GetMapping("/clubs/{clubId}/members/data/{memberId}")
    MemberResponse getMemberByUserAndClub(
            @PathVariable UUID clubId,
            @PathVariable UUID memberId);
}
