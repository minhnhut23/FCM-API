package com.project.fcm.notification_service.configs;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class FeignAuthInterceptor implements RequestInterceptor {
    @Override public void apply(RequestTemplate template) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            String token = (String) auth.getCredentials(); // hoặc lấy từ context khác
            if (token != null) {
                template.header("Authorization", "Bearer " + token);
            }
        }
    }
}