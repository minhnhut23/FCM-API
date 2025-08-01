package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.ClubRequest;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.ClubService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/clubs")
@RequiredArgsConstructor
public class ClubController {

    private final ClubService clubService;

    @GetMapping
    public ResponseEntity<?> getAllClubs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            int safePage = Math.max(page - 1, 0);
            int safeSize = Math.max(size, 1);
            Pageable pageable = PageRequest.of(safePage, safeSize);
            Page<ClubResponse> clubPage = clubService.getAllClubs(pageable);
            return ResponseEntity.ok(clubPage);
        } catch (Exception ex) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to get clubs: " + ex.getMessage()));
        }
    }

    @GetMapping("/{id}/intro")
    public ResponseEntity<?> getClubIntroduction(@PathVariable UUID id) {
        try {
            ClubResponse response = clubService.getClubIntroduction(id);
            return ResponseEntity.ok(response);
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Club not found with id: " + id));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to get club introduction: " + ex.getMessage()));
        }
    }

    // @GetMapping("/{id}/internal")
    // public ResponseEntity<?> getClubInternal(@PathVariable UUID id) {
    // try {
    // ClubResponse response = clubService.getClubInternal(id);
    // return ResponseEntity.ok(response);
    // } catch (NoSuchElementException ex) {
    // return ResponseEntity.status(HttpStatus.NOT_FOUND)
    // .body(new ErrorResponse("Club not found with id: " + id));
    // } catch (Exception ex) {
    // return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
    // .body(new ErrorResponse("Failed to get club internal info: " +
    // ex.getMessage()));
    // }
    // }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateClub(
            @PathVariable UUID id,
            @RequestBody ClubRequest request) {
        try {
            ClubResponse updated = clubService.updateClub(id, request);
            return ResponseEntity.ok(updated);
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Club not found to update: " + id));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Invalid request: " + ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to update club: " + ex.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchClubs(@RequestParam String keyword) {
        try {
            List<ClubResponse> results = clubService.searchClubsByName(keyword);
            return ResponseEntity.ok(results);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to search clubs: " + ex.getMessage()));
        }
    }

    @GetMapping("/{clubId}/members")
    public ResponseEntity<?> getMembersByClubId(@PathVariable UUID clubId) {
        try {
            List<MemberResponse> members = clubService.getMembersByClubId(clubId);
            return ResponseEntity.ok(members);
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Club not found with id: " + clubId));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to get club members: " + ex.getMessage()));
        }
    }
}