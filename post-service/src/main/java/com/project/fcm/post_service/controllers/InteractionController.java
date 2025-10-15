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

    @PostMapping("/react")
    public ResponseEntity<?> reactPost(Authentication auth,
                                       @RequestBody ReactPostRequest request) {
        try {
            String userId = (String) auth.getPrincipal();

            interactionService.reactPost(request, UUID.fromString(userId));

            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    @DeleteMapping("/un-react")
    public ResponseEntity<?> unreactPost(Authentication auth,
                                          @RequestBody ReactPostRequest request) {
        try {
            String userId = (String) auth.getPrincipal();

            interactionService.unreactPost(request, UUID.fromString(userId));

            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    @PutMapping("/react")
    public ResponseEntity<?> updateReactPost(Authentication auth,
                                              @RequestBody ReactPostRequest request) {
        try {
            String userId = (String) auth.getPrincipal();

            interactionService.updateReactPost(request, UUID.fromString(userId));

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

    @GetMapping("/interaction")
    public ResponseEntity<?> getEmojiByPost(@RequestParam UUID postId) {
        try {
            return ResponseEntity.ok(interactionService.getReactByPostId(postId));
        } catch (RuntimeException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

}
