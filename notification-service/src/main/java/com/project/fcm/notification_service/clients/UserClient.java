package com.project.fcm.notification_service.clients;

import com.project.fcm.notification_service.dtos.response.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "identify-service", url = "${identify.service.url}")
public interface UserClient {
    @GetMapping("/users/{id}")
    UserResponse getUserById(@PathVariable UUID id);
}
