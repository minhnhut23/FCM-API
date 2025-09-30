package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.responses.ClubFollowResponse;
import com.project.fcm.club_service.services.ClubFollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clubs")
@RequiredArgsConstructor
public class ClubFollowController {

    private final ClubFollowService clubFollowService;

    @PostMapping("/{clubId}/follow")
    public ResponseEntity<ClubFollowResponse> follow(@PathVariable UUID clubId) {
        return ResponseEntity.ok(clubFollowService.followClub(clubId));
    }

    @DeleteMapping("/{clubId}/unfollow")
    public ResponseEntity<Void> unfollow(@PathVariable UUID clubId) {
        clubFollowService.unfollowClub(clubId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me/followed")
    public ResponseEntity<List<ClubFollowResponse>> myFollowedClubs() {
        return ResponseEntity.ok(clubFollowService.getMyFollowedClubs());
    }

    @GetMapping("/{clubId}/followers")
    public ResponseEntity<List<ClubFollowResponse>> followers(@PathVariable UUID clubId) {
        return ResponseEntity.ok(clubFollowService.getFollowersByClub(clubId));
    }

}
