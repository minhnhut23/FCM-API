package com.project.fcm.conversation_service.clients;

import com.project.fcm.conversation_service.configs.NoAuthFeignConfig;
import com.project.fcm.conversation_service.dtos.responses.ClubResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "club-service-noauth",
        url = "${club.service.url}",
        configuration = NoAuthFeignConfig.class
)
public interface ClubClientNoAuth {
    @GetMapping("/clubs/name/{name}")
    ClubResponse getClubByName(@PathVariable String name);

//    @GetMapping("/clubs/{clubId}/members/data/{memberId}")
//    MemberResponse getMemberByUserAndClub(
//            @PathVariable UUID clubId,
//            @PathVariable UUID memberId);
}
