package com.project.fcm.notification_service.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.project.fcm.notification_service.dtos.requests.VerifyOtpRequest;
import com.project.fcm.notification_service.dtos.response.ErrorResponse;
import com.project.fcm.notification_service.services.EmailService;
import com.project.fcm.notification_service.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notification")
public class NotificationController {

    private final NotificationService notificationService;
    private final EmailService emailService;

    @GetMapping()
    public ResponseEntity<?> getNotification(Authentication auth,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size){
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(notificationService.findAllByCurrentUser(page, size, UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/read")
    public ResponseEntity<?> readNotification(Authentication auth, @RequestParam() UUID notiId) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(notificationService.updateStatus(UUID.fromString(userId), notiId));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PostMapping("/otp/send")
    public ResponseEntity<?> sendOtp(Authentication auth) {
        try {
            String userId = (String) auth.getPrincipal();
            emailService.sendOtp(UUID.fromString(userId));
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<?> verifyOtp(Authentication auth, @RequestBody VerifyOtpRequest request) {
        try {
        String userId = (String) auth.getPrincipal();
        emailService.verifyOtp(UUID.fromString(userId), request.getOtp());
        return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

}
