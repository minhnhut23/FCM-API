package com.project.fcm.identify_service.services.impls;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.project.fcm.identify_service.dtos.GoogleUser;
import com.project.fcm.identify_service.models.RefreshToken;
import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.repositories.RefreshTokenRepository;
import com.project.fcm.identify_service.services.AuthenticationService;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.project.fcm.identify_service.services.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImplement implements AuthenticationService {

    @Value("${google.client.id}")
    private String CLIENT_ID;
    @Value("${google.client.secret}")
    private String CLIENT_SECRET;
    private  GoogleIdTokenVerifier verifier;
    private final UserService userService;
    private final RefreshTokenRepository refreshTokenRepository;

    @PostConstruct
    public void init() throws Exception {
        verifier = new GoogleIdTokenVerifier.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JacksonFactory.getDefaultInstance()
        )
                .setAudience(Collections.singletonList(CLIENT_ID))
                .build();
    }
    
    @Override
    public GoogleUser verify(String idTokenString) {
        try {
            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken != null) {
                GoogleIdToken.Payload payload = idToken.getPayload();
                return new GoogleUser(
                        payload.getEmail()
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void handleCallback(String code, HttpServletResponse res) throws IOException {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("code", code);
        body.add("client_id", CLIENT_ID);
        body.add("client_secret", CLIENT_SECRET);
        body.add("redirect_uri", "http://localhost:8081/auth/google/callback");
        body.add("grant_type", "authorization_code");

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "https://oauth2.googleapis.com/token", request, Map.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            res.sendRedirect("http://localhost:666/auth/callback?error=Failed%20to%20exchange%20code");
            return;
        }

        String idToken = (String) response.getBody().get("id_token");

        GoogleUser googleUser = verify(idToken);
        if (googleUser == null) {
            res.sendRedirect("http://localhost:666/auth/callback?error=Invalid%20ID%20token");
            return;
        }

        try {
            User user = userService.findUserByEmail(googleUser.getEmail());
            if (user == null) {
                res.sendRedirect("http://localhost:666/auth/callback?error=User%20not%20found");
                return;
            }
            createRefreshToken(user, idToken);

            String redirectUri = "http://localhost:666/auth/callback?token=" + idToken;
            res.sendRedirect(redirectUri);

        } catch (Exception e) {
            String redirectUri = "http://localhost:666/auth/callback?error=" +
                    URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            res.sendRedirect(redirectUri);
        }
    }

    @Override
    public void createRefreshToken(User user, String idToken) {
        long refreshTokenDurationMs = 7 * 24 * 60 * 60 * 1000L; // 7 ngày

        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setExpiresAt(Instant.now().plusMillis(refreshTokenDurationMs));

        token.setToken(idToken);

        refreshTokenRepository.save(token);
    }

    @Override
    public Optional<RefreshToken> verifyExpiration(RefreshToken token) {
        if (token.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            return Optional.empty();
        }
        return Optional.of(token);
    }

    @Override
    public String refreshAccessToken(String refreshTokenStr) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new RuntimeException("Refresh token expired");
        }

        GoogleUser user = verify(refreshToken.getToken());
        if (user != null) {
            return refreshToken.getToken();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", CLIENT_ID);
        body.add("client_secret", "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");
        body.add("grant_type", "refresh_token");
        body.add("refresh_token", refreshTokenStr);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "https://oauth2.googleapis.com/token", request, Map.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Failed to refresh token from Google");
        }

        String newIdToken = (String) response.getBody().get("id_token");

        refreshToken.setToken(newIdToken);
        refreshToken.setExpiresAt(Instant.now().plusSeconds(3600));
        refreshTokenRepository.save(refreshToken);

        return newIdToken;
    }

    @Override
    public void logout(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token not found"));

        refreshTokenRepository.delete(refreshToken);
    }


}
