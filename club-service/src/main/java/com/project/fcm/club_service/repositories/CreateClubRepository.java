package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.CreateClubForm;
import com.project.fcm.club_service.models.enums.CreateClubStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CreateClubRepository extends JpaRepository<CreateClubForm, UUID> {

    Optional<CreateClubForm> findByName(String name);

    Optional<CreateClubForm> findByFounderId(UUID founderId);

    boolean existsByFounderId(UUID founderId);

    boolean existsByName(String name);

    boolean existsByFounderIdAndStatus(UUID founderId, CreateClubStatus status);

}
