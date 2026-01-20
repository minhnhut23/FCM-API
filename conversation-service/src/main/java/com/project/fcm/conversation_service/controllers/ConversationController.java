package com.project.fcm.conversation_service.controllers;

import com.project.fcm.conversation_service.dtos.requests.AddUserRequest;
import com.project.fcm.conversation_service.dtos.requests.CreateConversationRequest;
import com.project.fcm.conversation_service.dtos.requests.UpdateConversationRequest;
import com.project.fcm.conversation_service.dtos.requests.DeleteUserRequest;
import com.project.fcm.conversation_service.dtos.responses.ErrorResponse;
import com.project.fcm.conversation_service.services.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chat")
public class ConversationController {

    private final ConversationService conversationService;

    @GetMapping()
    public ResponseEntity<?> getByCurrentUser(Authentication auth) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(conversationService.getConversationListByUserId(UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(Authentication auth,
            @PathVariable UUID id) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(conversationService.getById(id, UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<?> readMessage(Authentication auth,
                                     @PathVariable UUID id) {
        try {
            String userId = (String) auth.getPrincipal();
            conversationService.markAsRead(id, UUID.fromString(userId));
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/user")
    public ResponseEntity<?> addUserToConversation(Authentication auth,
            @RequestBody AddUserRequest request) {
        try {
            String userId = (String) auth.getPrincipal();
            conversationService.addUserToConversation(request, UUID.fromString(userId));
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(value = "/create", consumes = { "multipart/form-data" })
    public ResponseEntity<?> createConversation(Authentication auth,
            @ModelAttribute CreateConversationRequest request) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(conversationService.createConversationByAdmin(request, UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(value = "/update", consumes = { "multipart/form-data" })
    public ResponseEntity<?> updateConversation(Authentication auth,
            @ModelAttribute UpdateConversationRequest request) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(conversationService.updateConversation(request, UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteConversation(Authentication auth,
            @PathVariable UUID id) {
        try {
            String userId = (String) auth.getPrincipal();
            conversationService.deleteConversation(id, UUID.fromString(userId));
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/user")
    public ResponseEntity<?> deleteUserConversation(Authentication auth,
            @RequestBody DeleteUserRequest request) {
        try {
            String userId = (String) auth.getPrincipal();
            conversationService.deleteUserConversation(request, UUID.fromString(userId));
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchConversation(Authentication auth,
            @RequestParam(required = false) String name) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(conversationService.searchConversation(name, UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }
}
