package com.project.fcm.event_service.clients;

import com.project.fcm.event_service.configs.AuthFeignConfig;
import com.project.fcm.event_service.dtos.responses.ClubResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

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
}
