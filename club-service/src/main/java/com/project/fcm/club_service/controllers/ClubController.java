package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.ClubFilter;
import com.project.fcm.club_service.dtos.requests.UpdateClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.services.ClubService;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.search.ClubSearchService;
import com.project.fcm.club_service.utils.SecurityUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/clubs")
@RequiredArgsConstructor
@Validated
public class ClubController {

    private final ClubService clubService;
    private final MemberService memberService;
    private final ClubSearchService clubSearchService;

    // ================= List Clubs =================
    @GetMapping
    public ResponseEntity<Page<ClubResponse>> getAllClubs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Pageable pageable = PageRequest.of(page - 1, size);

        ClubFilter filter = new ClubFilter();
        filter.setKeyword(keyword);
        filter.setSortBy(sortBy);
        filter.setDirection(direction);

        return ResponseEntity.ok(clubService.getAllClubs(pageable, filter));
    }

    // ================= Get Club Detail =================
    @GetMapping("/{id}")
    public ResponseEntity<ClubResponse> getClubDetail(@PathVariable UUID id) {
        ClubResponse response = clubService.getClubById(id);
        return ResponseEntity.ok(response);
    }

    // ================= Update Club =================
    @PutMapping(value = "/{id}", consumes = { "multipart/form-data" })
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ClubResponse> updateClub(
            @PathVariable UUID id,
            @ModelAttribute @Valid UpdateClubRequest request) {

        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("Please log in to continue."));

        boolean isAdmin = SecurityUtil.getCurrentUserRole().equals("ROLE_ADMIN");
        boolean isPresident = memberService.hasRole(currentUserId, id, "PRESIDENT");

        if (!isAdmin && !isPresident) {
            throw new AccessDeniedException("Only club president or admin can update club info");
        }

        ClubResponse updated = clubService.updateClub(id, request);
        return ResponseEntity.ok(updated);
    }

    // ================= Search Clubs =================
    @GetMapping("/search")
    public ResponseEntity<?> searchClub(@RequestParam String keyword) {
        if (keyword.isBlank()) {
            throw new IllegalArgumentException("Keyword must not be empty");
        }
        return ResponseEntity.ok(clubSearchService.searchClub(keyword));
    }

    @GetMapping("/name")
    public ResponseEntity<?> getClubByName(@RequestParam String name) {
        try {
            return ResponseEntity.ok(clubService.getClubByName(name));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }
}
