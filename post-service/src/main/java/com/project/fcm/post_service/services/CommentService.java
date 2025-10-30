package com.project.fcm.post_service.services;

import com.project.fcm.post_service.dtos.requests.CreateCommentRequest;
import com.project.fcm.post_service.dtos.requests.ReplyCommentRequest;
import com.project.fcm.post_service.dtos.requests.UpdateCommentRequest;
import com.project.fcm.post_service.dtos.responses.CommentResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface CommentService {
    CommentResponse createComment(CreateCommentRequest request, UUID postId, UUID userId);
    Page<CommentResponse> getCommentByPostId(UUID postId, int page, int size);
    CommentResponse updateComment(UpdateCommentRequest request, UUID commentId, UUID userId);
    CommentResponse replyComment(ReplyCommentRequest request, UUID commentId, UUID userId);
    void deleteComment(UUID id, UUID userId);
}
