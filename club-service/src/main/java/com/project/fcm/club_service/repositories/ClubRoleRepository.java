package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.ClubRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClubRoleRepository extends JpaRepository<ClubRole, UUID> {
    Optional<ClubRole> findByNameIgnoreCase(String name);

    Optional<ClubRole> findByNameIgnoreCaseAndClubId(String name, UUID clubId);

}
