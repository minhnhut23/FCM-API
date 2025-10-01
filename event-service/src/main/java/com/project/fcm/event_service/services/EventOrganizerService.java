package com.project.fcm.event_service.services;

import com.project.fcm.event_service.dtos.requests.EventOrganizerRequest;
import com.project.fcm.event_service.dtos.responses.EventOrganizerResponse;

import java.util.List;
import java.util.UUID;

public interface EventOrganizerService {
    EventOrganizerResponse inviteClub(UUID eventId, EventOrganizerRequest request);

    EventOrganizerResponse respondInvitation(UUID organizerId, boolean join);

    List<EventOrganizerResponse> getOrganizersByEvent(UUID eventId);
}
