package com.project.fcm.club_service.clients;

import com.project.fcm.club_service.dtos.responses.UserResponse;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "identify-service", url = "${identify.service.url}")
public interface UserClient {
    @GetMapping("/users/email")
    UserResponse getUserByEmail(
            @RequestParam String email);

    @GetMapping("/users/{id}")
    UserResponse getUserById(@PathVariable("id") UUID id);
}
