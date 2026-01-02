package com.project.fcm.event_service.repositories;

import com.project.fcm.event_service.models.EventOrganizer;
import com.project.fcm.event_service.models.enums.OrganizerStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EventOrganizerRepository extends JpaRepository<EventOrganizer, UUID> {
    List<EventOrganizer> findByEventId(UUID eventId);

    List<EventOrganizer> findByEventIdAndStatus(UUID eventId, OrganizerStatus status);

    List<EventOrganizer> findByClubId(UUID clubId);

    List<EventOrganizer> findByClubIdIn(List<UUID> clubIds);

    List<EventOrganizer> findByClubIdAndStatus(UUID clubId, OrganizerStatus status);
}
