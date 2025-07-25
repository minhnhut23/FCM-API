package com.project.fcm.identify_service.controllers;

import com.project.fcm.identify_service.dtos.requests.UpdateUserRequest;
import com.project.fcm.identify_service.dtos.responses.UserResponse;
import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(UserResponse.fromUser(user));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMe(Authentication auth, @RequestBody UpdateUserRequest request) {
        User user = (User) auth.getPrincipal();
        UserResponse updated = userService.updateCurrentUser(user.getId(), request);
        return ResponseEntity.ok(updated);
    }

}
