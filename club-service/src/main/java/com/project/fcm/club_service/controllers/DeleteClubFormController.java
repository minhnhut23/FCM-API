package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.DeleteClubRequest;
import com.project.fcm.club_service.dtos.responses.DeleteClubResponse;
import com.project.fcm.club_service.models.User;
import com.project.fcm.club_service.services.DeleteClubFormService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clubs/delete")
@RequiredArgsConstructor
public class DeleteClubFormController {

    private final DeleteClubFormService deleteClubFormService;

    @PostMapping
    public ResponseEntity<DeleteClubResponse> createDeleteRequest(
            Authentication auth,
            @Valid @RequestBody DeleteClubRequest request) {

        User user = (User) auth.getPrincipal();
        UUID requesterId = user.getId();

        return ResponseEntity.ok(
                deleteClubFormService.createDeleteRequest(requesterId, request));
    }

    @GetMapping
    public ResponseEntity<List<DeleteClubResponse>> getAllRequests() {
        return ResponseEntity.ok(deleteClubFormService.getAllRequests());
    }

    @PutMapping("/{requestId}/approve")
    public ResponseEntity<DeleteClubResponse> approveRequest(@PathVariable UUID requestId) {
        return ResponseEntity.ok(deleteClubFormService.approveRequest(requestId));
    }

    @PutMapping("/{requestId}/reject")
    public ResponseEntity<DeleteClubResponse> rejectRequest(
            @PathVariable UUID requestId,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(deleteClubFormService.rejectRequest(requestId, reason));
    }
}
