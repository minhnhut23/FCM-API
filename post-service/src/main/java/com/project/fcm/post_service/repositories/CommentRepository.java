package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CommentRepository extends JpaRepository<Comment, UUID> {
}
