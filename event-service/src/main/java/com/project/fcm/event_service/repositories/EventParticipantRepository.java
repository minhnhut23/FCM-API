package com.project.fcm.event_service.repositories;

import com.project.fcm.event_service.models.EventParticipant;
import com.project.fcm.event_service.models.enums.ParticipantStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

@Repository
public interface EventParticipantRepository extends JpaRepository<EventParticipant, UUID> {
    Optional<EventParticipant> findByEventIdAndUserId(UUID eventId, UUID userId);

    Page<EventParticipant> findAllByEventId(UUID eventId, Pageable pageable);

    Page<EventParticipant> findAllByEventIdAndStatus(UUID eventId, ParticipantStatus status, Pageable pageable);

    Page<EventParticipant> findAllByUserId(UUID userId, Pageable pageable);

    List<EventParticipant> findByEventIdAndUserIdIn(
            UUID eventId,
            List<UUID> userIds);

    List<EventParticipant> findByUserIdAndEvent_StartDateBetween(
            UUID userId, LocalDate startDate, LocalDate endDate);
}
