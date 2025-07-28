package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.StudentClub;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StudentClubRepository extends JpaRepository<StudentClub, UUID> {
    List<StudentClub> findAllByClubId(UUID clubId);
}
