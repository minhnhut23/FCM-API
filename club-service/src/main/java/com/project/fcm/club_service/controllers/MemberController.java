package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.LeaveClubFormRequest;
import com.project.fcm.club_service.dtos.responses.CleanupResponse;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.dtos.responses.KickMemberResponse;
import com.project.fcm.club_service.dtos.responses.LeaveClubFormResponse;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/clubs/{clubId}/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    // ================== Members ==================
    @GetMapping
    public ResponseEntity<Page<MemberResponse>> getMembersByClubId(
            @PathVariable UUID clubId,
            @RequestParam(required = false) MemberStatus status,
            @RequestParam(required = false) String keyword,
            Pageable pageable) {

        Page<MemberResponse> members = memberService.getMembersByClubId(clubId, status, keyword, pageable);
        return ResponseEntity.ok(members);
    }

    @PostMapping("/join")
    public ResponseEntity<?> joinClub(@PathVariable UUID clubId) {
        memberService.joinClub(clubId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "You have successfully joined the club."));
    }

    @DeleteMapping("/cancel")
    public ResponseEntity<?> cancelJoinClub(@PathVariable UUID clubId) {
        memberService.cancelJoinClub(clubId);
        return ResponseEntity.ok(Map.of("message", "Your join request has been cancelled."));
    }

    @PutMapping("/{memberId}/accept")
    public ResponseEntity<?> acceptMember(@PathVariable UUID clubId,
            @PathVariable UUID memberId) {
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));

        if (!memberService.hasRole(userId, clubId, "president")) {
            throw new AccessDeniedException("Only president can accept members");
        }

        memberService.updateMemberStatus(memberId, MemberStatus.ACTIVE);

        return ResponseEntity.ok(Map.of(
                "message", "Member accepted successfully",
                "memberId", memberId,
                "status", "ACTIVE"));
    }

    @PutMapping("/{memberId}/reject")
    public ResponseEntity<?> rejectMember(@PathVariable UUID clubId,
            @PathVariable UUID memberId) {
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));

        if (!memberService.hasRole(userId, clubId, "president")) {
            throw new AccessDeniedException("Only president can reject members");
        }

        memberService.deleteMember(memberId);

        return ResponseEntity.ok(Map.of(
                "message", "Member rejected successfully",
                "memberId", memberId,
                "status", "REJECTED"));
    }

    @PutMapping("/{memberId}/kick")
    public ResponseEntity<KickMemberResponse> kickMember(@PathVariable UUID clubId,
            @PathVariable UUID memberId,
            @RequestParam(required = false) String reason) {

        KickMemberResponse response = memberService.kickMember(memberId, clubId, reason);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/is-president/{userId}")
    public boolean isPresident(
            @PathVariable UUID clubId,
            @PathVariable UUID userId) {
        return memberService.isPresidentOfClub(userId, clubId);
    }

    @PutMapping("/{memberId}/role")
    public ResponseEntity<?> updateMemberRole(
            @PathVariable UUID clubId,
            @PathVariable UUID memberId,
            @RequestParam UUID roleId) {

        memberService.updateMemberRole(memberId, roleId);

        return ResponseEntity.ok(Map.of(
                "message", "Member role updated successfully",
                "memberId", memberId,
                "newRoleId", roleId));
    }

    @GetMapping("/data/{memberId}")
    public ResponseEntity<?> getMember(@PathVariable UUID clubId,
            @PathVariable UUID memberId) {
        try {
            MemberResponse member = memberService.getMemberById(clubId, memberId);
            return ResponseEntity.ok(member);
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Get member failed: " + ex.getMessage()));
        }
    }

    @PutMapping("/cleanup-out-members")
    public ResponseEntity<CleanupResponse> cleanUpOutMembers(@PathVariable UUID clubId) {
        return ResponseEntity.ok(memberService.cleanUpOutMembers(clubId));
    }

    // ================== Leave Club Requests ==================
    @PostMapping("/leave-clubs")
    public LeaveClubFormResponse requestLeave(@PathVariable UUID clubId,
            @RequestBody LeaveClubFormRequest request) {
        if (request.getReason() == null || request.getReason().trim().isEmpty()) {
            throw new RuntimeException("Reason is required");
        }
        request.setClubId(clubId);
        return memberService.createLeaveRequest(request);
    }

    @GetMapping("/leave-clubs")
    public ResponseEntity<Page<LeaveClubFormResponse>> getAllLeaveRequests(
            @PathVariable UUID clubId,
            Pageable pageable) {

        Page<LeaveClubFormResponse> leaveRequests = memberService.getAllLeaveRequests(clubId, pageable);
        return ResponseEntity.ok(leaveRequests);
    }

    @GetMapping("/leave-clubs/{requestId}")
    public LeaveClubFormResponse getLeaveRequest(@PathVariable UUID requestId) {
        return memberService.getLeaveRequestById(requestId);
    }

    @DeleteMapping("/leave-clubs")
    public ResponseEntity<?> cancelLeaveRequest(@RequestParam UUID clubId) {
        memberService.cancelLeaveRequest(clubId);
        return ResponseEntity.ok(Map.of("message", "Leave request canceled successfully."));
    }

    @PutMapping("/leave-clubs/{requestId}/approve")
    public LeaveClubFormResponse approveLeaveRequest(@PathVariable UUID requestId) {
        return memberService.processLeaveRequest(requestId, true);
    }

    @PutMapping("/leave-clubs/{requestId}/reject")
    public LeaveClubFormResponse rejectLeaveRequest(@PathVariable UUID requestId) {
        return memberService.processLeaveRequest(requestId, false);
    }
}
