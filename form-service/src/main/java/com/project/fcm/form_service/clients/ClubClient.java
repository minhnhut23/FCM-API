package com.project.fcm.form_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(name = "club-service", url = "${club.service.url}")
public interface ClubClient {

    @GetMapping("/clubs/role")
    String getUserRoleInClub(@RequestParam UUID clubId, @RequestParam UUID userId);

    @GetMapping("/clubs/member/check")
    boolean isMember(@RequestParam UUID clubId, @RequestParam UUID userId);

}
