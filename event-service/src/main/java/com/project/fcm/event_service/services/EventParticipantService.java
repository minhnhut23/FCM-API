package com.project.fcm.event_service.services;

import com.project.fcm.event_service.dtos.responses.EventParticipantResponse;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.dtos.responses.EventStatisticsResponse;
import com.project.fcm.event_service.dtos.responses.ParticipationCheckResponse;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.enums.ParticipantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface EventParticipantService {

    EventParticipantResponse joinEvent(UUID eventId);

    EventParticipantResponse cancelJoinEvent(UUID eventId);

    EventParticipantResponse checkIn(UUID eventId);

    Page<EventParticipantResponse> getParticipants(UUID eventId, ParticipantStatus status, Pageable pageable);

    Page<EventResponse> getMyEvents(Pageable pageable);

    Page<EventResponse> getEventsByUserId(UUID userId, Pageable pageable);

    ParticipationCheckResponse checkMyParticipation(UUID eventId);

    EventParticipantResponse markAttendanceByManager(UUID participantId);

    List<EventParticipantResponse> searchParticipants(UUID eventId, String keyword);

    EventStatisticsResponse getUserEventStatistics(UUID userId, LocalDate startDate, LocalDate endDate);

}