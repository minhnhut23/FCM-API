package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.RejectRequest;
import com.project.fcm.club_service.dtos.requests.UpdateMembersRequestDTO;
import com.project.fcm.club_service.dtos.responses.UpdateMembersResponse;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;
import com.project.fcm.club_service.services.UpdateMembersService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/update-members")
@RequiredArgsConstructor
public class UpdateMembersController {

    private final UpdateMembersService service;

    // ================= CREATE =================
    @PostMapping(value = "/clubs/{clubId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UpdateMembersResponse> create(
            @PathVariable UUID clubId,
            @RequestPart("data") UpdateMembersRequestDTO form,
            @RequestPart(value = "signatureFile", required = false) MultipartFile signatureFile) {
        return ResponseEntity.ok(
                service.createRequest(clubId, form, signatureFile));
    }

    // ================= GET ALL (GLOBAL) =================
    @GetMapping
    public ResponseEntity<Page<UpdateMembersResponse>> getAll(
            @RequestParam(required = false) MemberRequestStatus status,
            Pageable pageable) {
        return ResponseEntity.ok(service.getAll(status, pageable));
    }

    // ================= GET DETAIL =================
    @GetMapping("/{requestId}")
    public ResponseEntity<UpdateMembersResponse> getById(
            @PathVariable UUID requestId) {
        return ResponseEntity.ok(service.getById(requestId));
    }

    // ================= UPDATE (PENDING ONLY) =================
    @PutMapping("/{requestId}")
    public ResponseEntity<UpdateMembersResponse> update(
            @PathVariable UUID requestId,
            @RequestBody UpdateMembersRequestDTO form) {
        return ResponseEntity.ok(service.updateRequest(requestId, form));
    }

    // ================= APPROVE =================
    @PostMapping("/{requestId}/approve")
    public ResponseEntity<UpdateMembersResponse> approve(
            @PathVariable UUID requestId) {
        return ResponseEntity.ok(service.approve(requestId));
    }

    // ================= REJECT =================
    @PostMapping("/{requestId}/reject")
    public ResponseEntity<UpdateMembersResponse> reject(
            @PathVariable UUID requestId,
            @RequestBody RejectRequest body) {
        return ResponseEntity.ok(service.reject(requestId, body.getReason()));
    }

}
