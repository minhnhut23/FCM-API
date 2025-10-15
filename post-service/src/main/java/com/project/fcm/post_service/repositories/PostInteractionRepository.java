package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.PostInteraction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PostInteractionRepository extends JpaRepository<PostInteraction, UUID> {
    Optional<PostInteraction> findByPost_IdAndUserId (UUID postId, UUID userId);
    List<PostInteraction> findByPost_Id(UUID postId);
}
