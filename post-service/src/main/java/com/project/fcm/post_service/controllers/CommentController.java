package com.project.fcm.post_service.controllers;

import com.project.fcm.post_service.dtos.requests.CreateCommentRequest;
import com.project.fcm.post_service.dtos.requests.ReplyCommentRequest;
import com.project.fcm.post_service.dtos.requests.UpdateCommentRequest;
import com.project.fcm.post_service.dtos.responses.ErrorResponse;
import com.project.fcm.post_service.services.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/{postId}/comment")
    public ResponseEntity<?> createComment(Authentication auth,
                                        @PathVariable UUID postId,
                                        @RequestBody CreateCommentRequest request) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(
                    commentService.createComment(request, postId, UUID.fromString(userId))
            );
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Create comment failed: " + ex.getMessage()));
        }
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<?> getCommentByPostId(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @PathVariable UUID postId
    ) {
        try {
            return ResponseEntity.ok(commentService.getCommentByPostId(postId, page, size));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/comment/{commentId}")
    public ResponseEntity<?> updateComment (Authentication auth,
                                            @PathVariable UUID commentId,
                                            @RequestBody UpdateCommentRequest request) {

        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(
                    commentService.updateComment(request, commentId, UUID.fromString(userId))
            );
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Create comment failed: " + ex.getMessage()));
        }
    }

    @PostMapping("/comment/{commentId}/reply")
    public ResponseEntity<?> replyComment (Authentication auth,
                                           @PathVariable UUID commentId,
                                            @RequestBody ReplyCommentRequest request) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(
                    commentService.replyComment(request, commentId, UUID.fromString(userId))
            );
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Create comment failed: " + ex.getMessage()));
        }
    }

    @DeleteMapping("/comment/{commentId}")
    public ResponseEntity<?> deleteComment(Authentication auth, @PathVariable UUID commentId) {
        try {
            String userId = (String) auth.getPrincipal();
            commentService.deleteComment(commentId, UUID.fromString(userId));

            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Delete comment failed: " + ex.getMessage()));
        }
    }

}
