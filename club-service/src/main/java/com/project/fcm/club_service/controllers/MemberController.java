package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.dtos.responses.KickMemberResponse;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.data.domain.*;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/clubs/{clubId}/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping
    public ResponseEntity<?> getMembersByClubId(
            @PathVariable UUID clubId,
            @RequestParam(required = false) MemberStatus status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page - 1, size, sort);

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
    public ResponseEntity<?> acceptMember(
            @PathVariable UUID clubId,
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
    public ResponseEntity<?> rejectMember(
            @PathVariable UUID clubId,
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

    // @PutMapping("/{memberId}/role")
    // public ResponseEntity<?> updateMemberRole(
    // @PathVariable UUID memberId,
    // @RequestParam UUID newClubRoleId) {
    // memberService.updateMemberRole(memberId, newClubRoleId);
    // return ResponseEntity.ok().build();
    // }

    @PutMapping("/{memberId}/kick")
    public ResponseEntity<KickMemberResponse> kickMember(
            @PathVariable UUID clubId,
            @PathVariable UUID memberId,
            @RequestParam(required = false) String reason) {

        KickMemberResponse response = memberService.kickMember(memberId, clubId, reason);
        return ResponseEntity.ok(response);
    }

    // === For DataInitializer
    @GetMapping("/data/{memberId}")
    public ResponseEntity<?> getMember(
            @PathVariable UUID clubId,
            @PathVariable UUID memberId) {
        try {
            memberService.getMemberById(clubId, memberId);
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Get member failed: " + ex.getMessage()));
        }
    }

    @PutMapping("/cleanup-out-members")
    public String cleanUpOutMembers(@PathVariable UUID clubId) {
        return memberService.cleanUpOutMembers(clubId);
    }

}
