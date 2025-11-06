package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.User;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.MemberService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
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
    public ResponseEntity<?> joinClub(
            Authentication auth,
            @PathVariable UUID clubId) {
        try {
            User user = (User) auth.getPrincipal();
            UUID userId = user.getId();
            memberService.joinClub(userId, clubId);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Register failed: " + ex.getMessage()));
        }
    }

    @DeleteMapping("/cancel")
    public ResponseEntity<?> cancelJoinClub(
            @RequestParam UUID clubId,
            Authentication auth) {
        try {
            User user = (User) auth.getPrincipal();
            UUID userId = user.getId();
            memberService.cancelJoinClub(userId, clubId);

            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("User not found in club."));
        }
    }

    @PutMapping("/{memberId}/accept")
    public ResponseEntity<?> acceptMember(@PathVariable UUID memberId) {
        try {
            memberService.updateMemberStatus(memberId, MemberStatus.ACTIVE);
            return ResponseEntity.ok("Member accepted successfully");
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Accept member failed: " + ex.getMessage()));
        }
    }

    @PutMapping("/{memberId}/reject")
    public ResponseEntity<?> rejectMember(@PathVariable UUID memberId) {
        try {
            memberService.updateMemberStatus(memberId, MemberStatus.OUT);
            return ResponseEntity.ok("Member rejected successfully");
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Reject member failed: " + ex.getMessage()));
        }
    }

    @PutMapping("/{memberId}/role")
    public ResponseEntity<?> updateMemberRole(
            @PathVariable UUID memberId,
            @RequestParam UUID newClubRoleId) {
        try {
            memberService.updateMemberRole(memberId, newClubRoleId);
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Update role failed: " + ex.getMessage()));
        }
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<?> getMemberByUserAndClub(
            @PathVariable UUID clubId,
            @PathVariable UUID memberId) {
        try {
            return ResponseEntity.ok(memberService.getMemberByUserIdAndClubId(memberId, clubId));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Get member failed: " + ex.getMessage()));
        }
    }

}
