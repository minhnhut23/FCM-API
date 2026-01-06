package com.project.fcm.notification_service.clients;

import com.project.fcm.notification_service.dtos.responses.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(name = "identity-service", url = "${identity.service.url}")
public interface UserClient {
    @GetMapping("/users/{id}")
    UserResponse getUserById(@PathVariable UUID id);

    @GetMapping("/users/email")
    UserResponse getUserByEmail(@RequestParam String email);

    @GetMapping("/users/all")
    Page<UserResponse> getAdminUsers(@RequestParam int page,
                                     @RequestParam int size,
                                     @RequestParam String type);
}
