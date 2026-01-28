package com.project.fcm.identity_service.services.impls;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.project.fcm.identity_service.dtos.GoogleUser;
import com.project.fcm.identity_service.models.RefreshToken;
import com.project.fcm.identity_service.models.User;
//import com.project.fcm.identity_service.models.UserBanRecord;
import com.project.fcm.identity_service.repositories.RefreshTokenRepository;
//import com.project.fcm.identity_service.repositories.UserBanRecordRepository;
import com.project.fcm.identity_service.services.AuthenticationService;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.project.fcm.identity_service.services.UserService;
import com.project.fcm.identity_service.utils.BlacklistService;
import com.project.fcm.identity_service.utils.JwtService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImplement implements AuthenticationService {

    @Value("${google.client.id}")
    private String CLIENT_ID;
    @Value("${google.client.secret}")
    private String CLIENT_SECRET;
    @Value("${jwt.secret}")
    private String SECRET_KEY;
    private GoogleIdTokenVerifier verifier;
    private final UserService userService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final BlacklistService blacklistService;
//    private final UserBanRecordRepository banRecordRepository;

    @PostConstruct
    public void init() throws Exception {
        verifier = new GoogleIdTokenVerifier.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JacksonFactory.getDefaultInstance())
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
                        payload.getEmail());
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
                "https://oauth2.googleapis.com/token", request, Map.class);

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
//
//            Optional<UserBanRecord> activeBan = banRecordRepository
//                    .findFirstByUserIdAndBannedUntilAfterOrderByBannedUntilDesc(
//                            user.getId(), LocalDateTime.now());
//
//            boolean isBanned = activeBan.isPresent();
//            String bannedUntilString = activeBan
//                    .map(ban -> ban.getBannedUntil().toString())
//                    .orElse(null);

            String jwt = Jwts.builder()
                    .setSubject(user.getId().toString())
                    .claim("email", user.getEmail())
                    .claim("role", user.getRole().getName())
//                    .claim("isBanned", isBanned)
//                    .claim("bannedUntil", bannedUntilString)
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + Duration.ofDays(1).toMillis())) // 1 ngày
                    .signWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()), SignatureAlgorithm.HS256)
                    .compact();

            String refreshToken = createRefreshToken(user);

            ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshToken)
                    .httpOnly(true)
                    .secure(false)
                    .path("/")
                    .maxAge(Duration.ofDays(7))
                    .build();

            res.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

            String redirectUri = "http://localhost:666/auth/callback?token=" + jwt;
            res.sendRedirect(redirectUri);

        } catch (Exception e) {
            String redirectUri = "http://localhost:666/auth/callback?error=" +
                    URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            res.sendRedirect(redirectUri);
        }
    }

    @Override
    public String createRefreshToken(User user) {
        long refreshTokenDurationMs = 7 * 24 * 60 * 60 * 1000L; // 7 ngày

        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setExpiresAt(Instant.now().plusMillis(refreshTokenDurationMs));
        token.setToken(UUID.randomUUID().toString());

        refreshTokenRepository.save(token);

        return token.getToken();
    }

    @Override
    public String refreshAccessToken(String refreshTokenStr) {

        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new RuntimeException("Refresh token expired");
        }

        User user = refreshToken.getUser();

//        Optional<UserBanRecord> activeBan = banRecordRepository
//                .findFirstByUserIdAndBannedUntilAfterOrderByBannedUntilDesc(
//                        user.getId(), LocalDateTime.now());
//
//        boolean isBanned = activeBan.isPresent();
//        String bannedUntilString = activeBan
//                .map(ban -> ban.getBannedUntil().toString())
//                .orElse(null);

        return Jwts.builder()
                .setSubject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().getName())
//                .claim("isBanned", isBanned)
//                .claim("bannedUntil", bannedUntilString)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + Duration.ofDays(1).toMillis())) // 1 ngày
                .signWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()), SignatureAlgorithm.HS256)
                .compact();
    }

    @Override
    public void logout(String accessToken, String refreshToken, HttpServletResponse response) {
        RefreshToken rt = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Token not found"));

        Date expiry = jwtService.getExpiration(accessToken);
        blacklistService.add(accessToken, expiry);

        refreshTokenRepository.delete(rt);

        Cookie clearCookie = new Cookie("refreshToken", null);
        clearCookie.setHttpOnly(true);
        clearCookie.setSecure(true);
        clearCookie.setPath("/");
        clearCookie.setMaxAge(0);
        response.addCookie(clearCookie);
    }

    @Override
    public Optional<RefreshToken> verifyExpiration(RefreshToken token) {
        if (token.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            return Optional.empty();
        }
        return Optional.of(token);
    }

}
