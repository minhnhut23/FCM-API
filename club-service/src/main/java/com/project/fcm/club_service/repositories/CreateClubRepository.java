package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.CreateClubForm;
import com.project.fcm.club_service.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CreateClubRepository extends JpaRepository<CreateClubForm, UUID> {

    Optional<CreateClubForm> findByName(String name);

    Optional<CreateClubForm> findByFounder(User founder);

    boolean existsByFounder(User founder);

    boolean existsByName(String name);
}
