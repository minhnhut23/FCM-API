package com.project.fcm.event_service.controllers;

import com.project.fcm.event_service.dtos.requests.EventOrganizerRequest;
import com.project.fcm.event_service.dtos.responses.EventOrganizerResponse;
import com.project.fcm.event_service.services.EventOrganizerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/events/{eventId}/organizers")
@RequiredArgsConstructor
public class EventOrganizerController {

    private final EventOrganizerService organizerService;

    /** Trường mời CLB hoặc thêm trường vào danh sách tổ chức */
    @PostMapping("/invite")
    public ResponseEntity<EventOrganizerResponse> invite(
            @PathVariable UUID eventId,
            @RequestBody EventOrganizerRequest request) {
        return ResponseEntity.ok(organizerService.inviteClub(eventId, request));
    }

    /** CLB phản hồi lời mời */
    @PutMapping("/{organizerId}/respond")
    public ResponseEntity<EventOrganizerResponse> respond(
            @PathVariable UUID organizerId,
            @RequestParam boolean join) {
        return ResponseEntity.ok(organizerService.respondInvitation(organizerId, join));
    }

    /** Lấy danh sách tất cả tổ chức tham gia sự kiện */
    @GetMapping
    public ResponseEntity<List<EventOrganizerResponse>> list(@PathVariable UUID eventId) {
        return ResponseEntity.ok(organizerService.getOrganizersByEvent(eventId));
    }
}
