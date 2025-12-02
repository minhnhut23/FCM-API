package com.project.fcm.event_service.repositories;

import com.project.fcm.event_service.models.Event;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {

        Page<Event> findAllByOrderByStartDateDesc(Pageable pageable);

        @EntityGraph(attributePaths = { "images", "organizers", "locations", "locations.location" })
        Optional<Event> findWithDetailById(UUID id);

        @EntityGraph(attributePaths = {
                        "organizers",
                        "images"
        })
        Page<Event> findAllByOrganizers_ClubId(UUID clubId, Pageable pageable);

        boolean existsByName(String name);
}
