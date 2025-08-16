package com.project.fcm.notification_service.controllers;

import com.project.fcm.notification_service.dtos.response.ErrorResponse;
import com.project.fcm.notification_service.models.User;
import com.project.fcm.notification_service.services.NotificationService;
import com.project.fcm.notification_service.services.UserNotificationService;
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
    private final UserNotificationService userNotificationService;

    @GetMapping()
    public ResponseEntity<?> getNotification(Authentication auth,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size){
        try {
            User user = (User) auth.getPrincipal();
            return ResponseEntity.ok(notificationService.findAllByCurrentUser(page, size, user));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/read")
    public ResponseEntity<?> readNotification(Authentication auth, @RequestParam() UUID notiId) {
        try {
            User user = (User) auth.getPrincipal();
            return ResponseEntity.ok(userNotificationService.updateStatus(user, notiId));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

}
