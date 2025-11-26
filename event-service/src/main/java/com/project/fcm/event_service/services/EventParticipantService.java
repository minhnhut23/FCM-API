package com.project.fcm.event_service.services;

import com.project.fcm.event_service.dtos.requests.EventParticipantRequest;
import com.project.fcm.event_service.dtos.responses.EventParticipantResponse;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.models.enums.ParticipantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface EventParticipantService {
    EventParticipantResponse joinEvent(EventParticipantRequest request);

    EventParticipantResponse cancelJoinEvent(EventParticipantRequest request);

    EventParticipantResponse markAttendance(UUID eventId);

    Page<EventParticipantResponse> getParticipants(UUID eventId, ParticipantStatus status, Pageable pageable);

    Page<EventResponse> getMyEvents(Pageable pageable);

}
