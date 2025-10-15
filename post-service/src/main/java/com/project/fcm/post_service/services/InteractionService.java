package com.project.fcm.post_service.services;

import com.project.fcm.post_service.dtos.requests.ReactPostRequest;
import com.project.fcm.post_service.dtos.responses.PostReactResponse;
import com.project.fcm.post_service.models.Emoji;

import java.util.List;
import java.util.UUID;

public interface InteractionService {
    void reactPost(ReactPostRequest request, UUID userId);
    void unreactPost(ReactPostRequest request, UUID userId);
    void updateReactPost (ReactPostRequest request, UUID userId);
    PostReactResponse getReactByPostId(UUID postId);
    List<Emoji> getAllEmoji();

}
