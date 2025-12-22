package com.project.fcm.event_service.controllers;

import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.dtos.responses.ParticipationCheckResponse;
import com.project.fcm.event_service.search.EventSearchDocument;
import com.project.fcm.event_service.services.EventParticipantService;
import com.project.fcm.event_service.services.EventService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private final EventParticipantService participantService;

    // ================== Events ==================
    @GetMapping
    public ResponseEntity<Page<EventResponse>> getAllEvents(Pageable pageable) {
        return ResponseEntity.ok(eventService.getAllEvents(pageable));
    }

    @GetMapping("/club/{clubId}")
    public ResponseEntity<Page<EventResponse>> getEventsByClub(
            @PathVariable UUID clubId,
            Pageable pageable) {
        return ResponseEntity.ok(eventService.getEventsByClub(clubId, pageable));
    }

    @GetMapping("/{eventId}")
    public EventResponse getEventDetail(@PathVariable UUID eventId) {
        return eventService.getEventDetail(eventId);
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> create(
            @ModelAttribute EventCreateRequest request) {
        return ResponseEntity.ok(eventService.createEvent(request));
    }

    @PostMapping("/{eventId}/approve")
    public ResponseEntity<EventResponse> approveEvent(@PathVariable UUID eventId) {
        return ResponseEntity.ok(eventService.approveEvent(eventId));
    }

    @PostMapping("/{eventId}/reject")
    public ResponseEntity<EventResponse> rejectEvent(@PathVariable UUID eventId) {
        return ResponseEntity.ok(eventService.rejectEvent(eventId));
    }

    // ================== Search ==================
    @GetMapping("/search")
    public List<EventSearchDocument> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) List<UUID> organizerIds) {

        return eventService.searchEvents(keyword, status, fromDate, toDate, organizerIds);
    }

    // ================== My Events ==================
    @GetMapping("/me")
    public ResponseEntity<Page<EventResponse>> getMyJoinedEvents(Pageable pageable) {
        return ResponseEntity.ok(participantService.getMyEvents(pageable));
    }

    @GetMapping("/{eventId}/check-join")
    public ResponseEntity<ParticipationCheckResponse> checkMyParticipation(
            @PathVariable UUID eventId) {
        ParticipationCheckResponse response = participantService.checkMyParticipation(eventId);
        return ResponseEntity.ok(response);
    }

}
