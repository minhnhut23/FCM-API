package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.ClubInfoRequest;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.User;
import com.project.fcm.club_service.search.ClubSearchResponse;
import com.project.fcm.club_service.search.ClubSearchService;
import com.project.fcm.club_service.dtos.responses.ClubInfoResponse;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.ClubService;
import com.project.fcm.club_service.services.MemberService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.bytebuddy.description.ByteCodeElement.Member;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import java.util.*;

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
        try {
            int safePage = Math.max(page - 1, 0);
            int safeSize = Math.max(size, 1);
            Pageable pageable = PageRequest.of(safePage, safeSize);
            Page<ClubInfoResponse> clubPage = clubService.getAllClubs(pageable);
            return ResponseEntity.ok(clubPage);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to get clubs: " + ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getClubDetail(@PathVariable UUID id) {
        try {
            ClubInfoResponse response = clubService.getClubById(id);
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
            @RequestBody @Valid ClubInfoRequest request) {
        try {
            User user = (User) auth.getPrincipal();
            UUID currentUserId = user.getId();

            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            boolean isPresident = memberService.hasRole(currentUserId, id, "PRESIDENT");

            if (!isAdmin && !isPresident) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ErrorResponse("Only club president or admin can update club info"));
            }

            ClubInfoResponse updated = clubService.updateClub(id, request);
            return ResponseEntity.ok(updated);
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchClub(@RequestParam String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Keyword must not be empty"));
        }
        return ResponseEntity.ok(clubSearchService.searchClub(keyword));
    }

}