package com.project.fcm.event_service.controllers;

import com.project.fcm.event_service.dtos.responses.EventOrganizerResponse;
import com.project.fcm.event_service.services.EventOrganizerService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/events/event-organizers")
@RequiredArgsConstructor
public class EventOrganizerController {

    private final EventOrganizerService eventOrganizerService;

    @GetMapping("/requests")
    public List<EventOrganizerResponse> getOrganizerRequests() {
        return eventOrganizerService.getOrganizerRequests();
    }

    // ===== Chấp nhận organizer =====
    @PostMapping("/{organizerId}/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void acceptOrganizer(@PathVariable UUID organizerId) {
        eventOrganizerService.acceptOrganizer(organizerId);
    }

    // ===== Từ chối organizer =====
    @PostMapping("/{organizerId}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void rejectOrganizer(@PathVariable UUID organizerId) {
        eventOrganizerService.rejectOrganizer(organizerId);
    }
}
