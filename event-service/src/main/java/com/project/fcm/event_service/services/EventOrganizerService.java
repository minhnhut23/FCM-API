package com.project.fcm.event_service.services;

import com.project.fcm.event_service.dtos.responses.EventOrganizerResponse;

import java.util.List;
import java.util.UUID;

public interface EventOrganizerService {

    List<EventOrganizerResponse> getOrganizerRequests();

    EventOrganizerResponse acceptOrganizer(UUID organizerId);

    EventOrganizerResponse rejectOrganizer(UUID organizerId);
}
