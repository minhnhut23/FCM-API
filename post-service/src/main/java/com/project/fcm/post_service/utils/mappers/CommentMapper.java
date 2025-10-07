package com.project.fcm.post_service.utils.mappers;

import com.project.fcm.post_service.dtos.responses.CommentResponse;
import com.project.fcm.post_service.models.Comment;

public class CommentMapper {

    public static CommentResponse toResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setCommentId(comment.getId());
        response.setContent(comment.getContent());
        response.setUserId(comment.getUserId());
        response.setCreatedAt(comment.getCreatedAt());
        return response;
    }
}
