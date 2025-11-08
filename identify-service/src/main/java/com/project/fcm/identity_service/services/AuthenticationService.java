package com.project.fcm.identify_service.services;

import com.project.fcm.identify_service.dtos.GoogleUser;
import com.project.fcm.identify_service.models.RefreshToken;
import com.project.fcm.identify_service.models.User;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

public interface AuthenticationService {
    GoogleUser verify(String idToken);
    void handleCallback(String code, HttpServletResponse res) throws IOException;
    String createRefreshToken(User user);
    Optional<RefreshToken> verifyExpiration(RefreshToken token);
    String refreshAccessToken(String refreshToken);

    void logout(String token, String refreshToken, HttpServletResponse response);
}
