package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.PostImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PostImageRepository extends JpaRepository<PostImage, UUID> {
}
