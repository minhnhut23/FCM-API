package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubSemesterNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClubSemesterNotificationRepository extends JpaRepository<ClubSemesterNotification, UUID> {
    Optional<ClubSemesterNotification> findByClubFund_ClubAndSemesterAndYear(Club club, String semester, int year);
    boolean existsByClubFund_ClubAndSemesterAndYear(Club club, String semester, int year);
}
