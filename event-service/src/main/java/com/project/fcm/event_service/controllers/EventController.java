package com.project.fcm.event_service.controllers;

import com.project.fcm.event_service.dtos.requests.ApproveEventRequest;
import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.requests.RejectEventRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.dtos.responses.EventStatisticsResponse;
import com.project.fcm.event_service.dtos.responses.ParticipationCheckResponse;
import com.project.fcm.event_service.models.enums.EventStatus;
import com.project.fcm.event_service.search.EventSearchService;
import com.project.fcm.event_service.services.EventParticipantService;
import com.project.fcm.event_service.services.EventService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private final EventParticipantService participantService;

    // ================== Events ==================
    @GetMapping
    public Page<EventResponse> getAllEvents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            Pageable pageable) {
        eventService.autoEndEventsIfNeeded();
        return eventService.getAllEvents(pageable, keyword, status, fromDate, toDate);
    }

    @GetMapping("/club/{clubId}")
    public ResponseEntity<Page<EventResponse>> getEventsByClub(
            @PathVariable UUID clubId,
            @RequestParam(required = false) EventStatus status,
            Pageable pageable) {
        eventService.autoEndEventsIfNeeded();
        return ResponseEntity.ok(
                eventService.getEventsByClub(clubId, status, pageable));
    }

    @GetMapping("/{eventId}")
    public EventResponse getEventDetail(@PathVariable UUID eventId) {
        eventService.autoEndEventsIfNeeded();
        return eventService.getEventDetail(eventId);
    }

    @PostMapping("/create")
    public ResponseEntity<EventResponse> create(
            @Valid @ModelAttribute EventCreateRequest request) {
        return ResponseEntity.ok(eventService.createEvent(request));
    }

    @PostMapping("/{eventId}/approve")
    public ResponseEntity<EventResponse> approveEvent(
            @PathVariable UUID eventId,
            @RequestBody(required = false) ApproveEventRequest request) {
        String note = request != null ? request.getNote() : null;
        return ResponseEntity.ok(eventService.approveEvent(eventId, note));
    }

    @PostMapping("/{eventId}/reject")
    public ResponseEntity<EventResponse> rejectEvent(
            @PathVariable UUID eventId,
            @RequestBody RejectEventRequest request) {

        return ResponseEntity.ok(
                eventService.rejectEvent(eventId, request.getReason()));
    }

    // ================== My Events ==================
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<EventResponse>> getEventsByUserId(
            @PathVariable UUID userId,
            Pageable pageable) {
        return ResponseEntity.ok(participantService.getEventsByUserId(userId, pageable));
    }

    @GetMapping("/me")
    public ResponseEntity<Page<EventResponse>> getMyJoinedEvents(Pageable pageable) {
        return ResponseEntity.ok(participantService.getMyEvents(pageable));
    }

    @GetMapping("/managed")
    public Page<EventResponse> getManagedEvents(Pageable pageable) {
        return eventService.getManagedEvents(pageable);
    }

    @GetMapping("/{eventId}/check-join")
    public ResponseEntity<ParticipationCheckResponse> checkMyParticipation(
            @PathVariable UUID eventId) {
        ParticipationCheckResponse response = participantService.checkMyParticipation(eventId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    public ResponseEntity<?> getUserEventStatistics(
            @RequestParam UUID userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        if (startDate.isAfter(endDate)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "startDate must be before or equal to endDate"));
        }
        System.out.println("RAW = " + startDate + " | " + endDate);
        EventStatisticsResponse statistics = participantService.getUserEventStatistics(userId, startDate, endDate);
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/{eventId}/is-managed")
    public ResponseEntity<Map<String, Boolean>> isManagedEvent(@PathVariable UUID eventId) {
        boolean isManager = eventService.isManagerOfEvent(eventId);
        return ResponseEntity.ok(Map.of("isManager", isManager));
    }

}
