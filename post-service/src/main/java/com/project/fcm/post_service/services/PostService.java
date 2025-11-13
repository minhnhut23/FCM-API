package com.project.fcm.post_service.services;

import com.project.fcm.post_service.dtos.requests.CreatePostRequest;
import com.project.fcm.post_service.dtos.requests.UpdatePostRequest;
import com.project.fcm.post_service.dtos.responses.PostResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface PostService {
    PostResponse createPost(CreatePostRequest request, UUID userId, String role);
    PostResponse getPostById(UUID postId);
    Page<PostResponse> getAllPost(int page, int size);
    Page<PostResponse> getPostsByClubId(UUID clubId, int page, int size);
    Page<PostResponse> getPostByAdmin(int page, int size);
    PostResponse updatePost(UpdatePostRequest request, UUID postId, UUID userId, List<MultipartFile> images);
    Page<PostResponse> getByHashtag(String hashtag, int page, int size);
    void deletePost(UUID id, UUID userId);
}
