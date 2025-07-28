package com.project.fcm.identify_service.repositories;

import com.project.fcm.identify_service.models.RefreshToken;
import com.project.fcm.identify_service.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByUser(User user);
}
