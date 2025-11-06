package com.project.fcm.event_service.repositories;

import com.project.fcm.event_service.models.EventLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EventLocationRepository extends JpaRepository<EventLocation, UUID> {
    List<EventLocation> findByEventId(UUID eventId);
}
