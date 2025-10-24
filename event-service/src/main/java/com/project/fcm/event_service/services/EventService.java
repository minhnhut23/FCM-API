package com.project.fcm.event_service.services;

import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import java.util.UUID;

public interface EventService {

    Page<EventResponse> getAllEvents(Pageable pageable);

    Page<EventResponse> getEventsByClub(UUID clubId, Pageable pageable);

    EventResponse getEventDetail(UUID eventId);

    EventResponse createEvent(EventCreateRequest request);

    EventResponse approveEvent(UUID eventId);

    EventResponse rejectEvent(UUID eventId);

}
