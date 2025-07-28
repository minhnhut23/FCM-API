// 📁 controllers/ClubController.java
package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.ClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubMemberResponse;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.services.ClubService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/clubs")
@RequiredArgsConstructor
public class ClubController {

    private final ClubService clubService;

    @GetMapping
    public List<ClubResponse> getAllClubs() {
        return clubService.getAllClubs();
    }

    @GetMapping("/{id}/intro")
    public ClubResponse getClubIntroduction(@PathVariable UUID id) {
        return clubService.getClubIntroduction(id);
    }

    @GetMapping("/{id}/internal")
    public ClubResponse getClubInternal(@PathVariable UUID id) {
        return clubService.getClubInternal(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClubResponse> updateClub(
            @PathVariable UUID id,
            @Valid @RequestBody ClubRequest request
    ) {
        ClubResponse updated = clubService.updateClub(id, request);
        return ResponseEntity.ok(updated);
    }
     @GetMapping("/search")
    public List<ClubResponse> searchClubs(@RequestParam String keyword) {
        return clubService.searchClubsByName(keyword);
    }
    @GetMapping("/{clubId}/members")
public List<ClubMemberResponse> getMembersByClubId(@PathVariable UUID clubId) {
    return clubService.getMembersByClubId(clubId);
}

}
