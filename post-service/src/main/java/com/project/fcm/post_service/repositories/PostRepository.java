package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {
    Page<Post> findByIsDeletedFalseOrderByCreatedAtDesc(Pageable pageable);

    Page<Post> findByClub_ClubIdOrderByCreatedAtDesc(UUID clubId, Pageable pageable);

    Page<Post> findByAdminIsNotNullOrderByCreatedAtDesc(Pageable pageable);

    boolean existsByContentIgnoreCaseAndAdmin_UserId(String content, UUID userId);
    boolean existsByContentIgnoreCaseAndClub_UserId(String content, UUID userId);
    boolean existsByContentIgnoreCase(String content);
}
