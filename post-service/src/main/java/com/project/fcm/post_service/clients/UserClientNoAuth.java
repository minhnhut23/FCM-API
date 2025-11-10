package com.project.fcm.post_service.clients;

import com.project.fcm.post_service.configs.NoAuthFeignConfig;
import com.project.fcm.post_service.dtos.responses.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "identity-service-noauth",
        url = "${identity.service.url}",
        configuration = NoAuthFeignConfig.class
)
public interface UserClientNoAuth {
    @GetMapping("/users/email")
    UserResponse getUserByEmail(@RequestParam String email);
}
