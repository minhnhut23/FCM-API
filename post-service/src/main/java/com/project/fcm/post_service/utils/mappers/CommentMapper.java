package com.project.fcm.post_service.utils.mappers;

import com.project.fcm.post_service.dtos.responses.CommentResponse;
import com.project.fcm.post_service.models.Comment;

import java.util.List;

public class CommentMapper {

    public static CommentResponse toResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setCommentId(comment.getId());
        response.setContent(comment.getContent());
        response.setUserId(comment.getUserId());
        response.setCreatedAt(comment.getCreatedAt());
        response.setParentId(comment.getParentComment() != null ? comment.getParentComment().getId() : null);
        return response;
    }

    public static CommentResponse toPostResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setCommentId(comment.getId());
        response.setContent(comment.getContent());
        response.setUserId(comment.getUserId());
        response.setCreatedAt(comment.getCreatedAt());
        response.setParentId(comment.getParentComment() != null ? comment.getParentComment().getId() : null);

        if (comment.getReplies() != null && !comment.getReplies().isEmpty()) {
            List<CommentResponse> replyResponses = comment.getReplies().stream()
                    .map(CommentMapper::toResponse)
                    .toList();
            response.setReplies(replyResponses);
        }

        return response;
    }
}
