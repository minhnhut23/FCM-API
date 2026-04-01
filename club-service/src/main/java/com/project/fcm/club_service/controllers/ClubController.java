package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.UpdateClubRequestDTO;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.dtos.responses.MemberStatistic;
import com.project.fcm.club_service.services.ClubService;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/clubs")
@RequiredArgsConstructor
@Validated
public class ClubController {

    private final ClubService clubService;
    private final MemberService memberService;

    @GetMapping
    public ResponseEntity<Page<ClubResponse>> getAllClubs(
            Pageable pageable,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(clubService.getAllClubs(pageable, keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClubResponse> getClubDetail(@PathVariable UUID id) {
        return ResponseEntity.ok(clubService.getClubById(id));
    }

    @PutMapping(value = "/{id}/background", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClubResponse> updateBackground(
            @PathVariable UUID id,
            @RequestPart("background") MultipartFile backgroundFile) {

        Optional<UUID> userId = SecurityUtil.getCurrentUserId();

        if (userId.isEmpty() || !memberService.isPresidentOfClub(userId.get(), id)) {
            throw new AccessDeniedException("Only president can update club background");
        }

        return ResponseEntity.ok(
                clubService.updateBackground(id, backgroundFile));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ClubResponse>> getClubsByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(clubService.getClubsByUserId(userId));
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
    public ResponseEntity<List<ClubResponse>> searchClubs(@RequestParam String keyword) {
        return ResponseEntity.ok(clubService.searchClub(keyword));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ClubResponse> deleteClub(@PathVariable UUID id) {
        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can delete club");
        }
        return ResponseEntity.ok(clubService.deleteClub(id));
    }

    @GetMapping("/president-clubs")
    public List<UUID> getMyPresidentClub() {
        return memberService.getPresidentClubIds();
    }

    @GetMapping("/managed-clubs")
    public List<UUID> getManagedClubs() {
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not logged in"));
        return memberService.getManagedClub(userId);
    }

    @GetMapping("/statistics")
    public ResponseEntity<?> getMemberStatistics(
            @RequestParam UUID userId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        if (startDate.isAfter(endDate)) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("startDate must be before or equal to endDate"));
        }

        List<MemberStatistic> stats = memberService.getMemberStatistics(userId, startDate, endDate);
        System.out.println("DEBUG: Member statistics returned: " + stats);
        return ResponseEntity.ok(stats);
    }

}
