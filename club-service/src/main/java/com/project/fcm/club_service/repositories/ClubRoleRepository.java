package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClubRoleRepository extends JpaRepository<ClubRole, UUID> {

    Optional<ClubRole> findFirstByPriorityAndClubIsNull(int priority);

    Optional<ClubRole> findByClubAndPriority(Club club, int priority);

    List<ClubRole> findByClubIsNull();

    List<ClubRole> findByClub_Id(UUID clubId);

}
