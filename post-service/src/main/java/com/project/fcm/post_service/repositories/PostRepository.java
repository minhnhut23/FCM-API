package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {
}
