package com.project.fcm.conversation_service.controllers;

import com.project.fcm.conversation_service.dtos.request.AddUserRequest;
import com.project.fcm.conversation_service.dtos.request.CreateConversationRequest;
import com.project.fcm.conversation_service.dtos.response.ErrorResponse;
import com.project.fcm.conversation_service.services.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @PostMapping("/add-user")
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

    @PostMapping()
    public ResponseEntity<?> createConversation(Authentication auth,
                                                   @RequestBody CreateConversationRequest request) {
        try {
            String userId = (String) auth.getPrincipal();
            conversationService.createConversation(request, UUID.fromString(userId));
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

}
