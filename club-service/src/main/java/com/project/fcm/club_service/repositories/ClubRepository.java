package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClubRepository extends JpaRepository<Club, UUID>, JpaSpecificationExecutor<Club> {
    List<Club> findByNameContainingIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    Boolean existsByNameIgnoreCase(String name);

    Optional<Club> findByNameIgnoreCase(String name);
}
