package com.project.fcm.event_service.controllers;

import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.search.EventSearchDocument;
import com.project.fcm.event_service.search.EventSearchService;
import com.project.fcm.event_service.services.EventParticipantService;
import com.project.fcm.event_service.services.EventService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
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
    private final EventSearchService searchService;
    private final EventParticipantService participantService;

    @GetMapping
    public ResponseEntity<?> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                direction.equalsIgnoreCase("desc")
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending());

        return ResponseEntity.ok(eventService.getAllEvents(pageable));
    }

    @GetMapping("/club/{clubId}")
    public ResponseEntity<?> getEventsByClub(
            @PathVariable UUID clubId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDate") String sort,
            @RequestParam(defaultValue = "desc") String direction) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                direction.equalsIgnoreCase("desc")
                        ? Sort.by(sort).descending()
                        : Sort.by(sort).ascending());

        return ResponseEntity.ok(eventService.getEventsByClub(clubId, pageable));
    }

    @GetMapping("/{eventId}")
    public EventResponse getEventDetail(@PathVariable UUID eventId) {
        return eventService.getEventDetail(eventId);
    }

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@RequestBody EventCreateRequest request) {
        EventResponse response = eventService.createEvent(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{eventId}/approve")
    public ResponseEntity<EventResponse> approveEvent(@PathVariable UUID eventId) {
        EventResponse response = eventService.approveEvent(eventId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{eventId}/reject")
    public ResponseEntity<EventResponse> rejectEvent(@PathVariable UUID eventId) {
        EventResponse response = eventService.rejectEvent(eventId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public List<EventSearchDocument> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) List<UUID> organizerIds) {
        return searchService.searchAndFilter(keyword, status, fromDate, toDate, organizerIds);
    }

    @GetMapping("/me")
    public ResponseEntity<Page<EventResponse>> getMyJoinedEvents(Pageable pageable) {
        return ResponseEntity.ok(participantService.getMyEvents(pageable));
    }
}
