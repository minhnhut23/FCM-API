package com.project.fcm.identify_service.controllers;

import com.project.fcm.identify_service.dtos.requests.UpdateUserRequest;
import com.project.fcm.identify_service.dtos.responses.ErrorResponse;
import com.project.fcm.identify_service.dtos.responses.UserResponse;
import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.services.UserService;
import com.project.fcm.identify_service.utils.mappers.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<?> getUser(Authentication auth) {
        try {
            User user = (User) auth.getPrincipal();
            return ResponseEntity.ok(UserMapper.toUser(user));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateMe(Authentication auth, @RequestBody UpdateUserRequest request) {
        try {
            User user = (User) auth.getPrincipal();
            UserResponse updated = userService.updateCurrentUser(user.getId(), request);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            return ResponseEntity.ok(userService.searchUsers(keyword, page, size));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }

    }

    @GetMapping("/all")
    public ResponseEntity<?> allUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            return ResponseEntity.ok(userService.findAllUsers(page, size));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }

    }

    @GetMapping()
    public ResponseEntity<?> getUser(@RequestParam UUID id) {
        try {
            User user = userService.findUserById(id);
            return ResponseEntity.ok(UserMapper.toUser(user));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/student")
    public ResponseEntity<?> updateStudent(@RequestParam UUID studentId, @RequestBody UpdateUserRequest request) {
        try {
            UserResponse updated = userService.updateStudentUser(studentId, request);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

}
