package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.MemberService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping
    public ResponseEntity<?> registerToClub(
            @RequestParam UUID userId,
            @RequestParam UUID clubId) {
        try {
            memberService.registerToClub(userId, clubId);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Register failed: " + ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Unexpected error: " + ex.getMessage()));
        }
    }

    @DeleteMapping("/{userId}") // chua co vo dc trang cua clb nen k co memberid dc, chi co ben clb ms thay
    public ResponseEntity<?> unregisterFromClub(
            @RequestParam UUID userId,
            @RequestParam UUID clubId) {
        try {
            memberService.unregisterFromClub(userId, clubId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("User not found in club."));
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
