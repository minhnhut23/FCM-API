package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.UpdateMembersRequest;
import com.project.fcm.club_service.dtos.responses.MemberUpdateItemResponse;
import com.project.fcm.club_service.models.UpdateMembersRecord;
import com.project.fcm.club_service.models.enums.RequestStatus;
import com.project.fcm.club_service.services.UpdateMembersService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clubs/{clubId}/update-members")
@RequiredArgsConstructor
public class UpdateMembersController {

    private final UpdateMembersService updateMembersService;

    /**
     * President gửi request update roles
     */
    @PostMapping
    public ResponseEntity<?> sendUpdateMembersRequest(
            @PathVariable UUID clubId,
            @RequestBody UpdateMembersRequest request) {
        return ResponseEntity.ok(updateMembersService.sendUpdateMembersRequest(clubId, request));
    }

    /**
     * Admin approve request update roles
     */
    @PutMapping("/{requestId}/approve")
    public ResponseEntity<List<MemberUpdateItemResponse>> approveUpdateMembersRequest(
            @PathVariable UUID clubId,
            @PathVariable UUID requestId) {
        List<MemberUpdateItemResponse> result = updateMembersService.approveUpdateMembersRequest(requestId);
        return ResponseEntity.ok(result);
    }

    /**
     * Admin reject request update roles
     */
    @PutMapping("/{requestId}/reject")
    public ResponseEntity<String> rejectUpdateMembersRequest(
            @PathVariable UUID clubId,
            @PathVariable UUID requestId) {
        return ResponseEntity.ok(updateMembersService.rejectUpdateMembersRequest(requestId));
    }

    /**
     * Lấy tất cả request của club
     */
    @GetMapping
    public ResponseEntity<List<UpdateMembersRecord>> getRequestsByClub(
            @PathVariable UUID clubId,
            @RequestParam(required = false) RequestStatus status) {
        return ResponseEntity.ok(updateMembersService.getRequestsByClub(clubId, status));
    }

    /**
     * Lấy tất cả request của sender (current user)
     */
    @GetMapping("/my-requests")
    public ResponseEntity<List<UpdateMembersRecord>> getMyRequests(
            @PathVariable UUID clubId) {
        UUID senderId = UUID.fromString("00000000-0000-0000-0000-000000000000"); // sẽ thay bằng SecurityUtil nếu cần

        return ResponseEntity.ok(updateMembersService.getRequestsBySender(senderId));
    }

}
