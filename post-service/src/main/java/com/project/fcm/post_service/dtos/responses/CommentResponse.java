package com.project.fcm.post_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponse {
    private UUID commentId;

    private UUID userId;

    private String content;

    private LocalDateTime createdAt;

    private UUID parentId;

    private List<CommentResponse> replies;
}
