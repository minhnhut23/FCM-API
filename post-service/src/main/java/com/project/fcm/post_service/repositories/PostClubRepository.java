package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.Post;
import com.project.fcm.post_service.models.PostClub;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PostClubRepository extends JpaRepository<PostClub, UUID> {
    Optional<PostClub> findByPost(Post post);
}
