package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.ClubFollow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ClubFollowRepository extends JpaRepository<ClubFollow, UUID> {

    boolean existsByUserIdAndClubId(UUID userId, UUID clubId);

    void deleteByUserIdAndClubId(UUID userId, UUID clubId);

    List<ClubFollow> findAllByUserId(UUID userId);

    List<ClubFollow> findAllByClubId(UUID clubId);
}
