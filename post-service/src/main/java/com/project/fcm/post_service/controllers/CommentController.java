package com.project.fcm.post_service.controllers;

import com.project.fcm.post_service.dtos.requests.CreateCommentRequest;
import com.project.fcm.post_service.dtos.requests.CreatePostRequest;
import com.project.fcm.post_service.dtos.responses.ErrorResponse;
import com.project.fcm.post_service.services.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/comment")
    public ResponseEntity<?> createPost(Authentication auth,
                                        @RequestBody CreateCommentRequest request) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(
                    commentService.createComment(request, UUID.fromString(userId))
            );
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Create comment failed: " + ex.getMessage()));
        }
    }
}
