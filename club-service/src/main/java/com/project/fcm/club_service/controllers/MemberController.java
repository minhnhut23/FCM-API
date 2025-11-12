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
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page - 1, size, sort);

        Page<MemberResponse> members = memberService.getMembersByClubId(clubId, status, search, pageable);

        return ResponseEntity.ok(members);
    }

    @PostMapping("/join")
    public ResponseEntity<?> joinClub(@PathVariable UUID clubId) {
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));
        memberService.joinClub(userId, clubId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/cancel")
    public ResponseEntity<?> cancelJoinClub(@PathVariable UUID clubId) {
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));
        memberService.cancelJoinClub(userId, clubId);
        return ResponseEntity.noContent().build();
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
        return ResponseEntity.ok("Member accepted successfully");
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
        return ResponseEntity.ok("Member rejected successfully");
    }

    @PutMapping("/{memberId}/role")
    public ResponseEntity<?> updateMemberRole(
            @PathVariable UUID memberId,
            @RequestParam UUID newClubRoleId) {
        memberService.updateMemberRole(memberId, newClubRoleId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{memberId}/kick")
    public ResponseEntity<KickMemberResponse> kickMember(
            @PathVariable UUID clubId,
            @PathVariable UUID memberId,
            @RequestParam(required = false) String reason) {

        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));

        if (!memberService.hasRole(userId, clubId, "president")) {
            throw new AccessDeniedException("Only president can kick members");
        }

        KickMemberResponse response = memberService.kickMember(memberId, clubId, userId, reason);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{memberId}")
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

}
