package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.LeaveClubFormRequest;
import com.project.fcm.club_service.dtos.responses.LeaveClubFormResponse;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.LeaveClubService;
import com.project.fcm.club_service.utils.SecurityUtil;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/leave-club/{clubId}/leave-requests")
@RequiredArgsConstructor
public class LeaveClubFormController {

    private final LeaveClubService leaveClubService;

    @PostMapping
    public ResponseEntity<?> requestLeave(@PathVariable UUID clubId, @RequestBody LeaveClubFormRequest request) {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User chưa đăng nhập"));

        try {
            LeaveClubFormResponse response = leaveClubService.createRequestLeave(clubId, request, currentUserId);
            return ResponseEntity.ok(response);
        } catch (NoSuchElementException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Failed to submit leave request.");
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllLeaveRequests(@PathVariable UUID clubId, Pageable pageable) {
        try {
            Page<LeaveClubFormResponse> page = leaveClubService.getAllRequestsByClubId(clubId, pageable);
            return ResponseEntity.ok(page);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to retrieve leave requests: " + ex.getMessage()));
        }
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<?> getLeaveRequest(@PathVariable UUID clubId, @PathVariable UUID requestId) {
        try {
            LeaveClubFormResponse response = leaveClubService.getRequestById(requestId);
            return ResponseEntity.ok(response);
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Leave request not found with id: " + requestId));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to fetch leave request: " + ex.getMessage()));
        }
    }

    @DeleteMapping("/{requestId}")
    public ResponseEntity<?> cancelLeaveRequest(@PathVariable UUID requestId) {
        try {
            leaveClubService.cancelRequest(requestId);
            return ResponseEntity.ok("Leave request canceled successfully.");
        } catch (IllegalStateException | NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to cancel request: " + ex.getMessage()));
        }
    }

    @PutMapping("/{requestId}/process")
    public ResponseEntity<?> processLeaveRequest(
            @PathVariable UUID requestId,
            @RequestParam boolean approved,
            @RequestParam(required = false) UUID updatedById) {
        try {
            LeaveClubFormResponse response = leaveClubService.processRequest(requestId, approved, updatedById);
            return ResponseEntity.ok(response);
        } catch (IllegalStateException | NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to process leave request: " + ex.getMessage()));
        }
    }
}
