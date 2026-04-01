package com.project.fcm.event_service.clients;

import com.project.fcm.event_service.dtos.responses.PageDto;
import com.project.fcm.event_service.dtos.responses.UserResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(name = "identify-service", url = "${identify.service.url}")
public interface UserClient {

    @GetMapping("/users/search")
    Page<UserResponse> searchUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam int page,
            @RequestParam int size);

    @GetMapping("/users/{id}")
    UserResponse getUserById(@PathVariable UUID id);

    @GetMapping("/users/all")
    PageDto<UserResponse> getAllUsers(
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam String type);
}
