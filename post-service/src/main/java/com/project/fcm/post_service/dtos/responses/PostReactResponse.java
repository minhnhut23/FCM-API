package com.project.fcm.post_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostReactResponse {
    private UUID postId;
    private int Total;
    List<UserEmojiResponse> reactions;
}
