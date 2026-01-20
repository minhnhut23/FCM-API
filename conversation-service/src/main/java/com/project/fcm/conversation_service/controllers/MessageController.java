package com.project.fcm.conversation_service.controllers;

import com.project.fcm.conversation_service.dtos.requests.SendMessageRequest;
import com.project.fcm.conversation_service.dtos.responses.ErrorResponse;
import com.project.fcm.conversation_service.services.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chat/{conversationId}/message")
public class MessageController {

    private final MessageService messageService;

    @GetMapping()
    public ResponseEntity<?> getMessageByConversation(Authentication auth,
                                                      @PathVariable UUID conversationId,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "10") int size) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(messageService.getMessage(page, size, conversationId, UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PostMapping(consumes = { "multipart/form-data" } )
    public ResponseEntity<?> sendMessage(Authentication auth,
                                         @ModelAttribute SendMessageRequest request,
                                         @PathVariable UUID conversationId) {
        try {
            String userId = (String) auth.getPrincipal();
            messageService.sendMessage(request, conversationId, UUID.fromString(userId));
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

}
