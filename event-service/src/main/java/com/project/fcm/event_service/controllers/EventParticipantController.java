package com.project.fcm.event_service.controllers;

import com.project.fcm.event_service.dtos.requests.EventParticipantRequest;
import com.project.fcm.event_service.dtos.responses.EventParticipantResponse;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.models.enums.ParticipantStatus;
import com.project.fcm.event_service.services.EventParticipantService;
import com.project.fcm.event_service.utils.QrGeneratorService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.UUID;

@RestController
@RequestMapping("/events/{eventId}/participants")
@RequiredArgsConstructor
public class EventParticipantController {

    private final EventParticipantService participantService;
    private final QrGeneratorService qrGeneratorService;

    @PostMapping("/join")
    public ResponseEntity<EventParticipantResponse> joinEvent(
            @PathVariable UUID eventId,
            @RequestBody EventParticipantRequest request) {
        request.setEventId(eventId);
        return ResponseEntity.ok(participantService.joinEvent(request));
    }

    @PostMapping("/cancel")
    public ResponseEntity<EventParticipantResponse> cancelJoinEvent(
            @PathVariable UUID eventId,
            @RequestBody EventParticipantRequest request) {
        request.setEventId(eventId);
        return ResponseEntity.ok(participantService.cancelJoinEvent(request));
    }

    @PostMapping("/attendance")
    public ResponseEntity<EventParticipantResponse> markAttendance(
            @PathVariable UUID eventId) {
        return ResponseEntity.ok(participantService.markAttendance(eventId));
    }

    @GetMapping
    public ResponseEntity<Page<EventParticipantResponse>> getParticipants(
            @PathVariable UUID eventId,
            @RequestParam(required = false) ParticipantStatus status,
            Pageable pageable) {
        return ResponseEntity.ok(participantService.getParticipants(eventId, status, pageable));
    }

    @GetMapping("/generate-qr")
    public ResponseEntity<byte[]> generateQrForAttendance(
            @PathVariable UUID eventId,
            HttpServletRequest request) throws Exception {

        String host = request.getServerName();
        if ("event-service".equals(host)) {
            host = "localhost";
        }

        String baseUrl = String.format("%s://%s:%d",
                request.getScheme(),
                host,
                request.getServerPort());

        String qrUrl = baseUrl + "/events/" + eventId + "/participants/attendance";

        byte[] qrImage = qrGeneratorService.generateQrCode(qrUrl, 300, 300);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE)
                .body(qrImage);
    }

}
