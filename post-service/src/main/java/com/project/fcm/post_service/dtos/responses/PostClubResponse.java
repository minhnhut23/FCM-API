package com.project.fcm.post_service.dtos.responses;

import java.time.LocalDateTime;
import java.util.UUID;

public class PostClubResponse {
    private UUID postId;

    private UUID userId;

    private UUID clubId;

    private String content;

    private LocalDateTime createdAt;
}
