package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.Post;
import com.project.fcm.post_service.models.PostAdmin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PostAdminRepository extends JpaRepository<PostAdmin, UUID> {
    Optional<PostAdmin> findByPost(Post post);
}
