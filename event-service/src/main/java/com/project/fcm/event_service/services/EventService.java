package com.project.fcm.event_service.services;

import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.dtos.responses.EventStatisticsResponse;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.enums.EventStatus;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.UUID;

public interface EventService {

        Page<EventResponse> getAllEvents(
                        Pageable pageable,
                        String keyword,
                        String status,
                        LocalDate fromDate,
                        LocalDate toDate);

        Page<EventResponse> getEventsByClub(
                        UUID clubId,
                        EventStatus status,
                        Pageable pageable);

        Page<EventResponse> getManagedEvents(Pageable pageable);

        EventResponse getEventDetail(UUID id);

        EventResponse createEvent(EventCreateRequest request);

        EventResponse approveEvent(UUID eventId, String note);

        EventResponse rejectEvent(UUID eventId, String reason);

        boolean isManagerOfEvent(UUID eventId);

        void autoUpdateEventStatus();
}
