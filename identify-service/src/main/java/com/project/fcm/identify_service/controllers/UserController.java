package com.project.fcm.identify_service.controllers;

import com.project.fcm.identify_service.dtos.requests.UpdateUserRequest;
import com.project.fcm.identify_service.dtos.responses.ErrorResponse;
import com.project.fcm.identify_service.dtos.responses.UserResponse;
import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<?> getMe(Authentication auth) {
        try {
            User user = (User) auth.getPrincipal();
            return ResponseEntity.ok(UserResponse.fromUser(user));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMe(Authentication auth, @RequestBody UpdateUserRequest request) {
        User user = (User) auth.getPrincipal();
        UserResponse updated = userService.updateCurrentUser(user.getId(), request);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<UserResponse>> searchUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(userService.searchUsers(keyword, page, size));
    }

    @GetMapping("/all")
    public ResponseEntity<Page<UserResponse>> allUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(userService.findAllUsers(page, size));
    }

    @GetMapping()
    public ResponseEntity<UserResponse> getMe(@RequestParam UUID id) {
        User user = userService.findUserById(id);
        return ResponseEntity.ok(UserResponse.fromUser(user));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/student")
    public ResponseEntity<UserResponse> updateMe(@RequestParam UUID studentId, @RequestBody UpdateUserRequest request) {
        UserResponse updated = userService.updateStudentUser(studentId, request);
        return ResponseEntity.ok(updated);
    }

}
