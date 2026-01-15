package com.project.fcm.post_service.services.impls;

import com.project.fcm.post_service.dtos.requests.ReactPostRequest;
import com.project.fcm.post_service.dtos.responses.EmojiResponse;
import com.project.fcm.post_service.dtos.responses.PostReactResponse;
import com.project.fcm.post_service.messaging.NotificationSender;
import com.project.fcm.post_service.models.Emoji;
import com.project.fcm.post_service.models.Post;
import com.project.fcm.post_service.models.PostInteraction;
import com.project.fcm.post_service.repositories.EmojiRepository;
import com.project.fcm.post_service.repositories.PostInteractionRepository;
import com.project.fcm.post_service.repositories.PostRepository;
import com.project.fcm.post_service.services.InteractionService;
import com.project.fcm.post_service.utils.mappers.InteractionMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InteractionServiceImplement implements InteractionService {

    private final PostRepository postRepository;
    private final EmojiRepository emojiRepository;
    private final PostInteractionRepository interactionRepository;
    private final NotificationSender notificationSender;


    @Override
    @Transactional
    public void reactPost(ReactPostRequest request, UUID postId, UUID userId) {

        Emoji emoji = emojiRepository.findById(request.getEmojiId())
                .orElseThrow(() -> new RuntimeException("Emoji not found!"));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found!"));

        PostInteraction postInteraction = new PostInteraction();
        postInteraction.setPost(post);
        postInteraction.setEmoji(emoji);
        postInteraction.setUserId(userId);

        interactionRepository.save(postInteraction);

        if (post.getClub() != null) {
            if (post.getClub().getUserId() != userId) {
                notificationSender.sendNotification(
                        post.getClub().getUserId(),
                        "You get new interact your post",
                        "/post/" + post.getId()
                );
            }
        } else if (post.getAdmin() != null) {
            if (post.getAdmin().getUserId() != userId) {
                notificationSender.sendNotification(
                        post.getAdmin().getUserId(),
                        "You get new interact your post",
                        "/post/" + post.getId()
                );
            }
        }
    }

    @Override
    public void updateReactPost(ReactPostRequest request, UUID postId, UUID userId) {

        Emoji emoji = emojiRepository.findById(request.getEmojiId())
                .orElseThrow(() -> new RuntimeException("Emoji not found!"));

        Optional<PostInteraction> checkInteraction =
                interactionRepository.findByPost_IdAndUserId(postId, userId);

        if (checkInteraction.isEmpty()) {
            reactPost(request, postId, userId);
            return;
        }

        PostInteraction interaction = checkInteraction.get();

        if (interaction.getEmoji() != emoji) {
            interaction.setEmoji(emoji);

            interactionRepository.save(interaction);
        } else {
            interactionRepository.delete(interaction);
        }

    }

    @Override
    public PostReactResponse getReactByPostId(UUID postId) {

        List<PostInteraction> interactions = interactionRepository.findByPost_Id(postId);

        return InteractionMapper.toResponse(interactions);
    }

    @Override
    public List<EmojiResponse> getAllEmoji() {

        return InteractionMapper.toEmojiResponse(emojiRepository.findAll());
    }
}
