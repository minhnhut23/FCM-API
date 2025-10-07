package com.project.fcm.post_service.services;

import com.project.fcm.post_service.dtos.requests.CreateCommentRequest;
import com.project.fcm.post_service.dtos.responses.CommentResponse;

import java.util.UUID;

public interface CommentService {
    CommentResponse createComment(CreateCommentRequest request, UUID userId);
}
