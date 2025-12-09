package com.project.fcm.event_service.services;

import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.search.EventSearchDocument;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface EventService {
    Page<EventResponse> getAllEvents(Pageable pageable);

    Page<EventResponse> getEventsByClub(UUID clubId, Pageable pageable);

    EventResponse getEventDetail(UUID id);

    EventResponse createEvent(EventCreateRequest request);

    EventResponse approveEvent(UUID eventId);

    EventResponse rejectEvent(UUID eventId);

    List<EventSearchDocument> searchEvents(String keyword,
            String status,
            LocalDate fromDate,
            LocalDate toDate,
            List<UUID> organizerIds);
}
