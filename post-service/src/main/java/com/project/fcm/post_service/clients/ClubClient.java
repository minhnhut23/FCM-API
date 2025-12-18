package com.project.fcm.post_service.clients;

import com.project.fcm.post_service.dtos.responses.ClubFollowResponse;
import com.project.fcm.post_service.dtos.responses.MemberResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "club-service", url = "${club.service.url}")
public interface ClubClient {
    @GetMapping("/clubs/{clubId}/members/data/{memberId}")
    MemberResponse getMemberByUserAndClub(
            @PathVariable UUID clubId,
            @PathVariable UUID memberId);

    @GetMapping("/clubs/{clubId}/followers")
    List<ClubFollowResponse> getClubFollower (
            @PathVariable UUID clubId
    );
}
