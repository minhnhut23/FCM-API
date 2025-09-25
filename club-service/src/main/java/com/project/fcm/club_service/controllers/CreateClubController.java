package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.models.User;
import com.project.fcm.club_service.services.CreateClubService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

@RestController
@RequestMapping("/clubs/create")
@RequiredArgsConstructor
@Validated
public class CreateClubController {

    private final CreateClubService createClubService;
    private final Logger logger = Logger.getLogger(CreateClubController.class.getName());

    /**
     * Create a new club proposal
     */
    @PostMapping
    public ResponseEntity<CreateClubResponse> createClub(
            @Valid @RequestBody CreateClubRequest request) {
        return ResponseEntity.ok(createClubService.createClub(request));
    }

    /**
     * Get club proposal by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CreateClubResponse> getClubProposalById(@PathVariable UUID id) {
        CreateClubResponse response = createClubService.getProposalById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all club proposals
     */
    @GetMapping
    public ResponseEntity<List<CreateClubResponse>> getAllClubProposals() {
        List<CreateClubResponse> proposals = createClubService.getAllProposals();
        return ResponseEntity.ok(proposals);
    }

    /**
     * Approve a club proposal (Admin only)
     */
    @PutMapping("/{id}/approve")
    public ResponseEntity<CreateClubResponse> approveClub(
            @PathVariable UUID id,
            Authentication auth) {
        User user = (User) auth.getPrincipal();
        if (!"admin".equalsIgnoreCase(user.getRole().getName())) {
            throw new AccessDeniedException("Only admin can approve club proposals");
        }
        CreateClubResponse response = createClubService.approveProposal(id);
        logger.info("Admin " + user.getEmail() + " approved club proposal id: " + id);
        return ResponseEntity.ok(response);
    }

    /**
     * Reject a club proposal (Admin only)
     */
    @PutMapping("/{id}/reject")
    public ResponseEntity<CreateClubResponse> rejectClub(
            @PathVariable UUID id,
            Authentication auth) {
        User user = (User) auth.getPrincipal();
        if (!"admin".equalsIgnoreCase(user.getRole().getName())) {
            throw new AccessDeniedException("Only admin can reject club proposals");
        }
        CreateClubResponse response = createClubService.rejectProposal(id);
        logger.info("Admin " + user.getEmail() + " rejected club proposal id: " + id);
        return ResponseEntity.ok(response);
    }

    /**
     * Cancel a club proposal (by creator or admin)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelProposal(
            @PathVariable UUID id,
            Authentication auth) {
        User user = (User) auth.getPrincipal();
        logger.info("User " + user.getEmail() + " cancelled club proposal id: " + id);
        createClubService.cancelProposal(id);
        return ResponseEntity.noContent().build();
    }
}
