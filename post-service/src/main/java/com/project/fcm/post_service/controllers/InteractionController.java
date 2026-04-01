package com.project.fcm.post_service.controllers;

import com.project.fcm.post_service.dtos.requests.ReactPostRequest;
import com.project.fcm.post_service.services.InteractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class InteractionController {

    private final InteractionService interactionService;

    @PostMapping("/{postId}/react")
    public ResponseEntity<?> reactPost(Authentication auth,
                                       @PathVariable UUID postId,
                                       @RequestBody ReactPostRequest request) {
        try {
            String userId = (String) auth.getPrincipal();

            interactionService.reactPost(request, postId, UUID.fromString(userId));

            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    @PutMapping("/{postId}/react")
    public ResponseEntity<?> updateReactPost(Authentication auth,
                                              @PathVariable UUID postId,
                                              @RequestBody ReactPostRequest request) {
        try {
            String userId = (String) auth.getPrincipal();

            interactionService.updateReactPost(request, postId, UUID.fromString(userId));

            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    @GetMapping("/emoji")
    public ResponseEntity<?> getAllEmoji() {
        try {
            return ResponseEntity.ok(interactionService.getAllEmoji());
        } catch (RuntimeException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    @GetMapping("/{postId}/interaction")
    public ResponseEntity<?> getEmojiByPost(@PathVariable UUID postId) {
        try {
            return ResponseEntity.ok(interactionService.getReactByPostId(postId));
        } catch (RuntimeException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

}
