package com.project.fcm.identify_service.services;

import com.project.fcm.identify_service.models.RefreshToken;
import com.project.fcm.identify_service.models.User;

import java.util.Optional;
import java.util.UUID;

public interface JwtService {
    //JWT service
    String generateToken(User user);
    boolean validateToken(String token);
    String extractId(String token);

    //refreshToken service
    RefreshToken createRefreshToken(User user);
    Optional<RefreshToken> verifyExpiration(RefreshToken token);
    String refreshAccessToken(String refreshToken);

    void logout(User user);
}
