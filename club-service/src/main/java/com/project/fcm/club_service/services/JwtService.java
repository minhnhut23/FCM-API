package com.project.fcm.club_service.services;

import com.project.fcm.club_service.models.User;

public interface JwtService {
    boolean validateToken(String token);
    String extractId(String token);
}
