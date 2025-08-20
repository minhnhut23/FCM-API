package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.ClubInfoRequest;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.ClubInfoResponse;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.ClubService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/clubs")
@RequiredArgsConstructor
@Validated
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
            Page<ClubInfoResponse> clubPage = clubService.getAllClubs(pageable);
            return ResponseEntity.ok(clubPage);
        } catch (Exception ex) {
            ex.printStackTrace(); // 👈 in nguyên nhân gốc ra log
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to get clubs: " + ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getClubDetail(@PathVariable UUID id) {
        try {
            ClubInfoResponse response = clubService.getClubIntroduction(id);
            return ResponseEntity.ok(response);
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Club not found with id: " + id));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to get club introduction: " + ex.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateClub(
            @PathVariable UUID id,
            @RequestBody @Valid ClubInfoRequest request) {
        try {
            ClubInfoResponse updated = clubService.updateClub(id, request);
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
            List<ClubInfoResponse> results = clubService.searchClubsByName(keyword);
            return ResponseEntity.ok(results);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to search clubs: " + ex.getMessage()));
        }
    }
}