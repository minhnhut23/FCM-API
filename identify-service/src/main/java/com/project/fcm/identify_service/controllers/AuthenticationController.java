package com.project.fcm.identify_service.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.project.fcm.identify_service.dtos.GoogleUser;
import com.project.fcm.identify_service.dtos.requests.TokenRequest;
import com.project.fcm.identify_service.dtos.responses.JwtResponse;
import com.project.fcm.identify_service.models.RefreshToken;
import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.services.GoogleVerifierService;
import com.project.fcm.identify_service.services.JwtService;
import com.project.fcm.identify_service.services.UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.Map;


@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthenticationController {

    private final GoogleVerifierService googleVerifierService;

    private final UserService userService;

    private final JwtService jwtService;

//    @GetMapping("/google")
//    public ResponseEntity<?> googleLogin(@RequestBody TokenRequest tokenRequest) {
//
//        GoogleUser googleUser = googleVerifierService.verify(tokenRequest.getToken());
//
//        if (googleUser == null) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body("Invalid ID token");
//        }
//
//        try {
//            User user = userService.findUserByEmail(googleUser.getEmail());
//            String accessToken = jwtService.generateToken(user);
//            RefreshToken refreshToken = jwtService.createRefreshToken(user);
//
//            return ResponseEntity.ok(new JwtResponse(accessToken, refreshToken.getToken()));
//
//        } catch (RuntimeException e) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
//        }
//
//    }

    @GetMapping("/google")
    public void redirectToGoogle(HttpServletResponse response) throws IOException {
        String redirectUri = "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id=637234638772-t2gpntf8chh34gqcdmmrrml2k1qv7rd6.apps.googleusercontent.com"
                + "&redirect_uri=http://localhost:8081/auth/google/callback"
                + "&response_type=code"
                + "&scope=openid%20email%20profile"
                + "&access_type=offline";

        response.sendRedirect(redirectUri);
    }

    @GetMapping("/google/callback")
    public void handleGoogleCallback(@RequestParam("code") String code, HttpServletResponse res) throws IOException {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("code", code);
        body.add("client_id", "637234638772-t2gpntf8chh34gqcdmmrrml2k1qv7rd6.apps.googleusercontent.com");
        body.add("client_secret", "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");
        body.add("redirect_uri", "http://localhost:8081/auth/google/callback");
        body.add("grant_type", "authorization_code");

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "https://oauth2.googleapis.com/token", request, Map.class
        );

        if (response.getStatusCode() != HttpStatus.OK) {
            String redirectUri ="http://localhost:5173/auth/callback?error=Failed%20to%20exchange%20code";
            res.sendRedirect(redirectUri);
        }

        String idToken = (String) response.getBody().get("id_token");

        GoogleUser googleUser = googleVerifierService.verify(idToken);
        if (googleUser == null) {
            String redirectUri ="http://localhost:5173/auth/callback?error=Invalid%20ID%20token";
            res.sendRedirect(redirectUri);
        }

        try {
            User user = userService.findUserByEmail(googleUser.getEmail());

            //jwtService.createRefreshToken(user);

            String redirectUri ="http://localhost:5173/auth/callback?token="+ idToken;

            res.sendRedirect(redirectUri);

        } catch (RuntimeException | JsonProcessingException e) {
            String redirectUri ="http://localhost:5173/auth/callback?error=" + e.getMessage().replaceAll(" ", "%20");
            res.sendRedirect(redirectUri);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(Authentication auth) {
        User user = (User) auth.getPrincipal();

        jwtService.logout(user);

        return ResponseEntity.ok("Logout successful");
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody TokenRequest tokenRequest) {
        try {
            String refreshToken = tokenRequest.getToken();
            String newAccessToken = jwtService.refreshAccessToken(refreshToken);
            return ResponseEntity.ok(new JwtResponse(newAccessToken, refreshToken));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

}
