package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.Emoji;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EmojiRepository extends JpaRepository<Emoji, UUID> {
    boolean existsByCodeOrIconIgnoreCase(String code, String icon);

    Optional<Emoji> findByCode(String name);
}
