package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.UpdateClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.ClubService;
import com.project.fcm.club_service.search.ClubSearchService;
import com.project.fcm.club_service.utils.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clubs")
@RequiredArgsConstructor
@Validated
public class ClubController {

    private final ClubService clubService;
    private final ClubSearchService clubSearchService;

    // ================== Club (Thực tế) ==================
    @GetMapping
    public ResponseEntity<Page<ClubResponse>> getAllClubs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = Sort.by(direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy);
        Pageable pageable = PageRequest.of(page - 1, size, sort);

        return ResponseEntity.ok(clubService.getAllClubs(pageable, keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClubResponse> getClubDetail(@PathVariable UUID id) {
        return ResponseEntity.ok(clubService.getClubById(id));
    }

    @GetMapping("/my-clubs")
    public ResponseEntity<List<ClubResponse>> getMyClubs() {
        return ResponseEntity.ok(clubService.getMyClubs());
    }

    @GetMapping("/my-managed")
    public ResponseEntity<List<ClubResponse>> getMyManagedClubs() {
        return ResponseEntity.ok(clubService.getManagedClubs());
    }

    @GetMapping("/my-followed")
    public ResponseEntity<List<ClubResponse>> getMyFollowedClubs() {
        return ResponseEntity.ok(clubService.getFollowedClubs());
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<?> getClubByName(@PathVariable String name) {
        try {
            return ResponseEntity.ok(clubService.getClubByName(name));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchClub(@RequestParam String keyword) {
        if (keyword.isBlank()) {
            throw new IllegalArgumentException("Keyword must not be empty");
        }
        return ResponseEntity.ok(clubSearchService.searchClub(keyword));
    }

    @PutMapping(value = "/{id}", consumes = { "multipart/form-data" })
    public ResponseEntity<ClubResponse> updateClub(
            @PathVariable UUID id,
            @ModelAttribute @Valid UpdateClubRequest request) {
        return ResponseEntity.ok(clubService.updateClub(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ClubResponse> deleteClub(@PathVariable UUID id) {
        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can delete club");
        }
        return ResponseEntity.ok(clubService.deleteClub(id));
    }

}
