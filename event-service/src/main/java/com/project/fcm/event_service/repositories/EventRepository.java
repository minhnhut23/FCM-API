package com.project.fcm.event_service.repositories;

import com.project.fcm.event_service.models.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {
    List<Event> findByClubId(UUID clubId);
}
