package com.project.fcm.club_service.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.fcm.club_service.dtos.requests.UpdateClubRequestDTO;
import com.project.fcm.club_service.dtos.responses.UpdateClubResponse;
import com.project.fcm.club_service.models.enums.RequestClubStatus;
import com.project.fcm.club_service.services.UpdateClubService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/clubs/update")
public class UpdateClubController {

    private final UpdateClubService updateClubService;

    // ================= CREATE =================
    @PostMapping(value = "/{clubId}", consumes = "multipart/form-data")
    public ResponseEntity<UpdateClubResponse> createRequest(
            @PathVariable UUID clubId,
            @ModelAttribute UpdateClubRequestDTO request) {

        return ResponseEntity.ok(
                updateClubService.createUpdateRequest(clubId, request));
    }

    // ================= QUERY =================

    // Admin only
    @GetMapping
    public ResponseEntity<Page<UpdateClubResponse>> getAll(
            @RequestParam(required = false) RequestClubStatus status,
            Pageable pageable) {

        return ResponseEntity.ok(
                updateClubService.getAll(status, pageable));
    }

    // Admin / President
    @GetMapping("/club/{clubId}")
    public ResponseEntity<List<UpdateClubResponse>> getByClub(@PathVariable UUID clubId) {
        return ResponseEntity.ok(updateClubService.getByClub(clubId));
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<UpdateClubResponse> getDetail(@PathVariable UUID requestId) {
        return ResponseEntity.ok(updateClubService.getDetail(requestId));
    }

    // ================= ACTION =================

    @PostMapping("/{requestId}/approve")
    public ResponseEntity<Void> approve(@PathVariable UUID requestId) {
        updateClubService.approve(requestId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{requestId}/reject")
    public ResponseEntity<Void> reject(
            @PathVariable UUID requestId,
            @RequestParam String reason) {

        updateClubService.reject(requestId, reason);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{requestId}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable UUID requestId) {
        updateClubService.cancel(requestId);
        return ResponseEntity.ok().build();
    }
}
