package com.project.fcm.identify_service.controllers;

import com.project.fcm.identify_service.dtos.GoogleUser;
import com.project.fcm.identify_service.dtos.requests.TokenRequest;
import com.project.fcm.identify_service.dtos.responses.JwtResponse;
import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.services.GoogleVerifierService;
import com.project.fcm.identify_service.services.JwtService;
import com.project.fcm.identify_service.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthenticationController {

    @Autowired
    private final GoogleVerifierService googleVerifierService;

    @Autowired
    private final UserService userService;

    @Autowired
    private final JwtService jwtService;

    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(@RequestBody TokenRequest tokenRequest) {

        GoogleUser googleUser = googleVerifierService.verify(tokenRequest.getToken());

        if (googleUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid ID token");
        }

        try {
            User user = userService.findUserByEmail(googleUser.getEmail());
            String jwt = jwtService.generateToken(user);
            return ResponseEntity.ok(new JwtResponse(jwt));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }

    }

}
