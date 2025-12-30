package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.requests.RejectClubRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.CreateClubService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/clubs/create")
@RequiredArgsConstructor
@Validated
public class CreateClubController {

    private final CreateClubService createClubService;

    @PostMapping
    public ResponseEntity<CreateClubResponse> createClub(
            @Valid @ModelAttribute CreateClubRequest request) {
        return ResponseEntity.ok(createClubService.createClub(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CreateClubResponse> getClubProposalById(@PathVariable UUID id) {
        CreateClubResponse response = createClubService.getProposalById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<CreateClubResponse>> getAllClubProposals() {
        List<CreateClubResponse> proposals = createClubService.getAllProposals();
        return ResponseEntity.ok(proposals);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<CreateClubResponse> approveClub(@PathVariable UUID id) {
        CreateClubResponse response = createClubService.approveProposal(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<CreateClubResponse> rejectClub(
            @PathVariable UUID id,
            @RequestBody RejectClubRequest request) {

        CreateClubResponse response = createClubService.rejectProposal(id, request.getReason());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelProposal(@PathVariable UUID id) {
        createClubService.cancelProposal(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<?> exportForm(@PathVariable UUID id) {
        try {
            byte[] pdf = createClubService.exportClubPdf(id);

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=club-" + id + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdf);

        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }
}