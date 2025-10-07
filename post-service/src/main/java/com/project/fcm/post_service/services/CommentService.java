package com.project.fcm.post_service.services;

import com.project.fcm.post_service.dtos.requests.CreateCommentRequest;
import com.project.fcm.post_service.dtos.requests.UpdateCommentRequest;
import com.project.fcm.post_service.dtos.responses.CommentResponse;
import com.project.fcm.post_service.models.Comment;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface CommentService {
    CommentResponse createComment(CreateCommentRequest request, UUID userId);
    Page<CommentResponse>  findCommentByPostId(UUID postId, int page, int size);
    CommentResponse updateComment(UpdateCommentRequest request, UUID userId);
}
