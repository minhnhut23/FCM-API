package com.project.fcm.post_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostResponse {
    private UUID postId;

    private UUID userId;

    private UUID clubId;

    private String content;

    private List<String> imagesUrl;

    private LocalDateTime createdAt;

    private List<UserEmojiResponse> reactions;
    private int totalReactions;
}
