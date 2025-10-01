package com.project.fcm.event_service.repositories;

import com.project.fcm.event_service.models.EventImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EventImageRepository extends JpaRepository<EventImage, UUID> {
    List<EventImage> findByEventId(UUID eventId);
}
