package com.project.fcm.event_service.services;

import com.project.fcm.event_service.dtos.requests.EventRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;

import java.util.List;
import java.util.UUID;

public interface EventService {

    EventResponse createEvent(EventRequest request);

    EventResponse updateEvent(UUID id, EventRequest request);

    EventResponse getEventById(UUID id);

    List<EventResponse> getEventsByClub(UUID clubId);

    void deleteEvent(UUID id);
}
