package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.LeaveClubFormRequest;
import com.project.fcm.club_service.dtos.responses.LeaveClubFormResponse;
import com.project.fcm.club_service.services.LeaveClubService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/clubs/{clubId}/leave-clubs")
@RequiredArgsConstructor
public class LeaveClubFormController {

    private final LeaveClubService leaveClubService;

    // Tạo yêu cầu rời khỏi CLB
    @PostMapping
    public LeaveClubFormResponse requestLeave(
            @PathVariable UUID clubId,
            @RequestBody LeaveClubFormRequest request) {

        if (request.getReason() == null || request.getReason().trim().isEmpty()) {
            throw new RuntimeException("Reason is required");
        }

        request.setClubId(clubId);
        return leaveClubService.createRequestLeave(request);
    }

    // Lấy tất cả leave requests của CLB
    @GetMapping
    public ResponseEntity<Page<LeaveClubFormResponse>> getAllLeaveRequests(
            @PathVariable UUID clubId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDic) {

        Sort.Direction sortDirection = sortDic.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(sortDirection, sortBy));

        Page<LeaveClubFormResponse> result = leaveClubService.getAllRequestsByClubId(clubId, pageable);
        return ResponseEntity.ok(result);
    }

    // Lấy thông tin leave request theo requestId
    @GetMapping("/{requestId}")
    public LeaveClubFormResponse getLeaveRequest(@PathVariable UUID requestId) {
        return leaveClubService.getRequestById(requestId);
    }

    // Hủy leave request
    @DeleteMapping("/{requestId}")
    public String cancelLeaveRequest(@PathVariable UUID requestId) {
        leaveClubService.cancelRequest(requestId);
        return "Leave request canceled successfully.";
    }

    // Approve leave request
    @PutMapping("/{requestId}/approve")
    public LeaveClubFormResponse approveLeaveRequest(@PathVariable UUID requestId) {
        return leaveClubService.processRequest(requestId, true);
    }

    // Reject leave request
    @PutMapping("/{requestId}/reject")
    public LeaveClubFormResponse rejectLeaveRequest(@PathVariable UUID requestId) {
        return leaveClubService.processRequest(requestId, false);
    }
}
