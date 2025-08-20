package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.DeleteClubForm;
import com.project.fcm.club_service.models.enums.DeleteClubStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DeleteClubFormRepository extends JpaRepository<DeleteClubForm, UUID> {
    List<DeleteClubForm> findByStatus(DeleteClubStatus status);
}
