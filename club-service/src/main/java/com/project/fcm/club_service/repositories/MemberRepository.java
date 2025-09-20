package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberRepository extends JpaRepository<Member, UUID> {
    List<Member> findAllByClubId(UUID clubId);

    Optional<Member> findByUserIdAndClubId(UUID userId, UUID clubId);

    boolean existsByUserIdAndClubId(UUID userId, UUID clubId);

    Boolean existsByUserAndClub(User user, Club club);
}
