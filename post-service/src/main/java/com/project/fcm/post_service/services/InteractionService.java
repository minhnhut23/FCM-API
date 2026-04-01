package com.project.fcm.post_service.services;

import com.project.fcm.post_service.dtos.requests.ReactPostRequest;
import com.project.fcm.post_service.dtos.responses.EmojiResponse;
import com.project.fcm.post_service.dtos.responses.PostReactResponse;

import java.util.List;
import java.util.UUID;

public interface InteractionService {
    void reactPost(ReactPostRequest request, UUID postId, UUID userId);
    void updateReactPost (ReactPostRequest request, UUID postId, UUID userId);
    PostReactResponse getReactByPostId(UUID postId);
    List<EmojiResponse>  getAllEmoji();

}
