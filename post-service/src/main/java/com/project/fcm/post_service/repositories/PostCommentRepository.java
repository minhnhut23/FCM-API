package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.PostComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PostCommentRepository extends JpaRepository<PostComment, UUID> {

}
