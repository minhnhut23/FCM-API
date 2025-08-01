package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.LeaveClubForm;
import com.project.fcm.club_service.models.enums.LeaveClubStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LeaveClubFormRepository extends JpaRepository<LeaveClubForm, UUID> {
    List<LeaveClubForm> findAllByStatus(LeaveClubStatus status);

    List<LeaveClubForm> findByStudentClub_Club_Id(UUID clubId);

    Page<LeaveClubForm> findByStudentClub_Club_Id(UUID clubId, Pageable pageable);

}
