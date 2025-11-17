package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Follower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FollowerRepository extends JpaRepository<Follower, UUID> {

    boolean existsByUserIdAndClubId(UUID userId, UUID clubId);

    void deleteByUserIdAndClubId(UUID userId, UUID clubId);

    List<Follower> findAllByUserId(UUID userId);

    List<Follower> findAllByClubId(UUID clubId);

    int countByClubId(UUID clubId);

}
