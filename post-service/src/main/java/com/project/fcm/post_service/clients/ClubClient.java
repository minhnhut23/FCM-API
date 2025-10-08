package com.project.fcm.post_service.clients;

import com.project.fcm.post_service.dtos.responses.MemberResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "club-service", url = "${club.service.url}")
public interface ClubClient {
    @GetMapping("/clubs/{clubId}/members/{memberId}")
    MemberResponse getMemberByUserAndClub(
            @PathVariable UUID clubId,
            @PathVariable UUID memberId);
}
