package com.project.fcm.identify_service.utils;

import lombok.AllArgsConstructor;
<<<<<<< HEAD
import lombok.NoArgsConstructor;
=======
>>>>>>> feature/club-information-management
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
@AllArgsConstructor
public class BlacklistService {
    private final StringRedisTemplate redisTemplate;

    public void add(String token, Date expiry) {
        long ttl = expiry.getTime() - System.currentTimeMillis();
        redisTemplate.opsForValue().set("blacklist:" + token, "true", ttl, TimeUnit.MILLISECONDS);
    }

    public boolean isBlacklisted(String token) {
        return redisTemplate.hasKey("blacklist:" + token);
    }
}
