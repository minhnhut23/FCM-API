package com.project.fcm.identify_service.services;

import com.project.fcm.identify_service.models.User;

public interface JwtService {
    String generateToken(User user);
    boolean validateToken(String token);
    String extractEmail(String token);
}
