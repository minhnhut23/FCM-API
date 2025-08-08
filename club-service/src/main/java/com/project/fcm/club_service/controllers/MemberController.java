package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.User;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.MemberService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/clubs/{clubId}/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping
    public ResponseEntity<?> getMembersByClubId(@PathVariable UUID clubId) {
        try {
            List<MemberResponse> members = memberService.getMembersByClubId(clubId);
            return ResponseEntity.ok(members);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to get club members: " + ex.getMessage()));
        }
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
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Unexpected error: " + ex.getMessage()));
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
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Unexpected error: " + ex.getMessage()));
        }
    }

    // Chấp nhận member tham gia (ví dụ đổi trạng thái member thành 'active')
    @PutMapping("/{memberId}/accept")
    public ResponseEntity<?> acceptMember(@PathVariable UUID memberId) {
        try {
            memberService.acceptMember(memberId);
            return ResponseEntity.ok("Member accepted successfully");
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Accept failed: " + ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Unexpected error: " + ex.getMessage()));
        }
    }

    // Từ chối member tham gia (ví dụ xóa hoặc đổi trạng thái 'rejected')
    @PutMapping("/{memberId}/reject")
    public ResponseEntity<?> rejectMember(@PathVariable UUID memberId) {
        try {
            memberService.rejectMember(memberId);
            return ResponseEntity.ok("Member rejected successfully");
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Reject failed: " + ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Unexpected error: " + ex.getMessage()));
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
                    .body(new ErrorResponse("Update failed: " + ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Unexpected error: " + ex.getMessage()));
        }
    }

}
