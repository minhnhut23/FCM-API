package com.project.fcm.event_service.clients;

import com.project.fcm.event_service.configs.AuthFeignConfig;
import com.project.fcm.event_service.dtos.responses.ClubResponse;
import com.project.fcm.event_service.dtos.responses.MemberResponse;
import com.project.fcm.event_service.models.enums.MemberStatus;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "club-service", url = "${club.service.url}", configuration = AuthFeignConfig.class)
public interface ClubClient {
    @GetMapping("/clubs/{id}")
    ClubResponse getClubById(@PathVariable UUID id);

    @GetMapping("/clubs/name/{name}")
    ClubResponse getClubByName(@PathVariable String name);

    @GetMapping("/clubs/president-clubs")
    List<UUID> getPresidentClubIds();

    @GetMapping("/clubs/managed-clubs")
    List<UUID> getManagedClubIds();

    @GetMapping("/clubs/{clubId}/members/user-ids")
    List<UUID> getMembersUserIdByClubId(@PathVariable("clubId") UUID clubId);

    @GetMapping("/clubs/{clubId}/members")
    Page<MemberResponse> getMembersByClubId(
            @PathVariable UUID clubId,
            @RequestParam(required = false) MemberStatus status,
            @RequestParam(required = false) String keyword,
            Pageable pageable);
}
