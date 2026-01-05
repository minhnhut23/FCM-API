package com.project.fcm.post_service.utils.mappers;

import com.project.fcm.post_service.dtos.responses.EmojiResponse;
import com.project.fcm.post_service.dtos.responses.PostReactResponse;
import com.project.fcm.post_service.dtos.responses.UserEmojiResponse;
import com.project.fcm.post_service.models.Emoji;
import com.project.fcm.post_service.models.PostInteraction;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class InteractionMapper {
    public static PostReactResponse toResponse(List<PostInteraction> interactions){
        if (interactions == null || interactions.isEmpty()) {
            return null;
        }

        UUID postId = interactions.get(0).getPost().getId();

        int total = interactions.size();

        List<UserEmojiResponse> reactions = interactions.stream()
                .map(interaction -> new UserEmojiResponse(
                        interaction.getUserId(),
                        interaction.getEmoji().getId()
                ))
                .collect(Collectors.toList());

        return new PostReactResponse(postId, total, reactions);
    }

    public static List<EmojiResponse> toEmojiResponse(List<Emoji> emojis) {
        return emojis.stream()
                .map(e -> new EmojiResponse(
                        e.getId(),
                        e.getCode(),
                        e.getIcon()
                ))
                .toList();
    }
}
