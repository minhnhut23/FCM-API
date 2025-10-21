package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.PostHashtag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PostHashtagRepository extends JpaRepository<PostHashtag, UUID> {
}
