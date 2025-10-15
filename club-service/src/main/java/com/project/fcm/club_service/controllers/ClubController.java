package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.UpdateClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.search.ClubSearchService;
import com.project.fcm.club_service.services.ClubService;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/clubs")
@RequiredArgsConstructor
@Validated
public class ClubController {

    private final ClubService clubService;
    private final MemberService memberService;
    private final ClubSearchService clubSearchService;

    @GetMapping
    public ResponseEntity<?> getAllClubs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (page < 1 || size < 1) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Page and size must be greater than 0"));
        }
        try {
            Pageable pageable = PageRequest.of(page - 1, size);
            Page<ClubResponse> clubPage = clubService.getAllClubs(pageable);
            return ResponseEntity.ok(clubPage);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to get clubs: " + ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getClubDetail(@PathVariable UUID id) {
        try {
            ClubResponse response = clubService.getClubById(id);
            return ResponseEntity.ok(response);
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Club not found with id: " + id));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> updateClub(
            @PathVariable UUID id,
            Authentication auth,
            @RequestBody @Valid UpdateClubRequest request) {
        try {
            UUID currentUserId = SecurityUtil.getCurrentUserId()
                    .orElseThrow(() -> new RuntimeException("User chưa đăng nhập"));

            boolean isAdmin = SecurityUtil.hasRole(auth, "ROLE_ADMIN");
            boolean isPresident = memberService.hasRole(currentUserId, id, "PRESIDENT");

            if (!isAdmin && !isPresident) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ErrorResponse("Only club president or admin can update club info"));
            }

            ClubResponse updated = clubService.updateClub(id, request);
            return ResponseEntity.ok(updated);
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchClub(@RequestParam String keyword) {
        if (keyword.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Keyword must not be empty"));
        }
        return ResponseEntity.ok(clubSearchService.searchClub(keyword));
    }

    @GetMapping("/name")
    public ResponseEntity<?> getClubByName(@RequestParam String name) {
        try {
            ClubResponse response = clubService.getClubByName(name);
            return ResponseEntity.ok(response);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }
}
