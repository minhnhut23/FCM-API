package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.models.User;
import com.project.fcm.club_service.services.CreateClubService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clubs/create")
@RequiredArgsConstructor
@Validated
public class CreateClubController {

    private final CreateClubService clubProposalService;

    @PostMapping
    public ResponseEntity<CreateClubResponse> createClubProposal(
            Authentication auth,
            @RequestBody @Valid CreateClubRequest request) {

        User user = (User) auth.getPrincipal();
        request.setFounderId(user.getId());
        CreateClubResponse response = clubProposalService.createProposal(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CreateClubResponse> getClubProposalById(@PathVariable UUID id) {
        CreateClubResponse response = clubProposalService.getProposalById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<CreateClubResponse>> getAllClubProposals() {
        List<CreateClubResponse> proposals = clubProposalService.getAllProposals();
        return ResponseEntity.ok(proposals);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<CreateClubResponse> approveClubProposal(@PathVariable UUID id) {
        CreateClubResponse response = clubProposalService.approveProposal(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<CreateClubResponse> rejectClubProposal(@PathVariable UUID id) {
        CreateClubResponse response = clubProposalService.rejectProposal(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClubProposal(@PathVariable UUID id) {
        clubProposalService.deleteProposal(id);
        return ResponseEntity.noContent().build();
    }
}
