package com.project.fcm.post_service.controllers;

import com.project.fcm.post_service.dtos.requests.CreatePostRequest;
import com.project.fcm.post_service.dtos.requests.UpdatePostRequest;
import com.project.fcm.post_service.dtos.responses.ErrorResponse;
import com.project.fcm.post_service.services.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class PostController {
    private final PostService postService;

    @PostMapping(value = "/create", consumes = { "multipart/form-data" } )
    public ResponseEntity<?> createPost(Authentication auth,
                                        @ModelAttribute CreatePostRequest request) {
        try {
            String userId = (String) auth.getPrincipal();
            Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
            String role = authorities.iterator().next().getAuthority();
            return ResponseEntity.ok(
                    postService.createPost(request, UUID.fromString(userId), role)
            );
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Create post failed: " + ex.getMessage()));
        }
    }

    @GetMapping("/{postId}")
    public ResponseEntity<?> getPostById(@PathVariable UUID postId) {
        try {
            return ResponseEntity.ok(postService.getPostById(postId));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllPost(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            return ResponseEntity.ok(postService.getAllPost(page, size));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/club/{clubId}")
    public ResponseEntity<?> getPostsByClubId(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @PathVariable UUID clubId
    ) {
        try {
            return ResponseEntity.ok(postService.getPostsByClubId(clubId, page, size));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/admin")
    public ResponseEntity<?> getPostsByAdmin(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            return ResponseEntity.ok(postService.getPostByAdmin(page, size));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/{postId}")
    public ResponseEntity<?> updatePost (Authentication auth,
                                         @RequestPart("data") UpdatePostRequest request,
                                         @PathVariable UUID postId,
                                         @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(postService.updatePost(request, postId, UUID.fromString(userId), images));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/hashtag")
    public ResponseEntity<?> getPostByHashtag(
            @RequestParam String hashtag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            return ResponseEntity.ok(postService.getByHashtag(hashtag, page, size));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<?> deletePostById(Authentication auth, @PathVariable UUID postId){
        try {
            String userId = (String) auth.getPrincipal();
            postService.deletePost(postId, UUID.fromString(userId));
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }
}
