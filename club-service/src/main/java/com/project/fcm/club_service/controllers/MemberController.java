package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.MemberRequestDTO;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.MemberRequestResponse;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;
import com.project.fcm.club_service.models.enums.MemberRequestType;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
        return ResponseEntity.ok(memberService.getMembersByClubId(clubId, status, keyword, pageable));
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

    @GetMapping("/user-ids")
    public List<UUID> getMembersUserIdByClubId(@PathVariable UUID clubId) {
        return memberService.getMembersUserIdByClubId(clubId);
    }

    @GetMapping("/managers")
    public List<MemberResponse> getManagerMembers(@PathVariable UUID clubId) {
        return memberService.getManagerMembers(clubId);
    }

    // ================== Join Club ==================
    @PostMapping("/join")
    public ResponseEntity<MemberRequestResponse> joinClub(@PathVariable UUID clubId) {
        MemberRequestDTO dto = MemberRequestDTO.builder()
                .clubId(clubId)
                .type(MemberRequestType.JOIN)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memberService.createMemberRequest(dto));
    }

    // ================== Leave Club ==================
    @PostMapping("/leave")
    public ResponseEntity<MemberRequestResponse> requestLeave(
            @PathVariable UUID clubId,
            @RequestParam(required = false) String reason) {

        String leaveReason = (reason == null || reason.isBlank()) ? "No reason provided" : reason;

        MemberRequestDTO dto = MemberRequestDTO.builder()
                .clubId(clubId)
                .reason(leaveReason)
                .type(MemberRequestType.LEAVE)
                .build();

        MemberRequestResponse response = memberService.createMemberRequest(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ================== Kick Member ==================
    @PutMapping("/{memberId}/kick")
    public ResponseEntity<MemberRequestResponse> kickMember(@PathVariable UUID memberId,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(memberService.kickMember(memberId,
                reason != null && !reason.isBlank() ? reason : "No reason provided"));
    }

    // ================== Member Requests (Common) ==================
    @GetMapping("/requests")
    public ResponseEntity<Page<MemberRequestResponse>> getAllMemberRequests(
            @PathVariable UUID clubId,
            @RequestParam(required = false) MemberRequestType type,
            @RequestParam(required = false) MemberRequestStatus status,
            Pageable pageable) {

        return ResponseEntity.ok(
                memberService.getAllMemberRequests(clubId, type, status, pageable));
    }

    @GetMapping("/requests/{requestId}")
    public MemberRequestResponse getMemberRequest(@PathVariable UUID requestId) {
        return memberService.getMemberRequestById(requestId);
    }

    @DeleteMapping("/requests/cancel")
    public ResponseEntity<?> cancelRequest(@PathVariable UUID clubId) {
        try {
            memberService.cancelMemberRequest(clubId);
            return ResponseEntity.ok(Map.of("message", "Pending request canceled successfully"));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    @PutMapping("/requests/{requestId}/approve")
    public MemberRequestResponse approveRequest(@PathVariable UUID requestId) {
        return memberService.processMemberRequest(requestId, true);
    }

    @PutMapping("/requests/{requestId}/reject")
    public MemberRequestResponse rejectRequest(@PathVariable UUID requestId) {
        return memberService.processMemberRequest(requestId, false);
    }

    @GetMapping("/permission/president")
    public ResponseEntity<Boolean> isPresident(@PathVariable UUID clubId) {

        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new AccessDeniedException("Not logged in"));

        return ResponseEntity.ok(
                memberService.isPresidentOfClub(userId, clubId));
    }

    @GetMapping("/permission/manager")
    public ResponseEntity<Boolean> isManager(@PathVariable UUID clubId) {

        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new AccessDeniedException("Not logged in"));

        return ResponseEntity.ok(
                memberService.isManagerOfClub(userId, clubId));
    }
}
