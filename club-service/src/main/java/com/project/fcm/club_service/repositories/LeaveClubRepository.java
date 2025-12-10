package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.LeaveClubForm;
import com.project.fcm.club_service.models.enums.LeaveClubStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LeaveClubRepository extends JpaRepository<LeaveClubForm, UUID> {

    Page<LeaveClubForm> findByMember_Club_Id(UUID clubId, Pageable pageable);

    Page<LeaveClubForm> findByMember_Id(UUID memberId, Pageable pageable);

    boolean existsByMember_IdAndMember_Club_IdAndStatus(UUID memberId, UUID clubId, LeaveClubStatus status);

    boolean existsByMember_UserIdAndMember_Club_IdAndStatus(UUID userId, UUID clubId, LeaveClubStatus status);

    Optional<LeaveClubForm> findByMember_User_IdAndMember_Club_IdAndStatus(
            UUID userId,
            UUID clubId,
            LeaveClubStatus status);

}
