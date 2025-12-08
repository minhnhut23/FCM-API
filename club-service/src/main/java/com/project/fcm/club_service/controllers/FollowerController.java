package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.responses.FollowerResponse;
import com.project.fcm.club_service.services.FollowerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clubs")
@RequiredArgsConstructor
public class FollowerController {

    private final FollowerService followerService;

    @GetMapping("/{clubId}/followers")
    public ResponseEntity<List<FollowerResponse>> followers(@PathVariable UUID clubId) {
        return ResponseEntity.ok(followerService.getFollowersByClub(clubId));
    }

    @PostMapping("/{clubId}/follow")
    public ResponseEntity<FollowerResponse> follow(@PathVariable UUID clubId) {
        return ResponseEntity.ok(followerService.followClub(clubId));
    }

    @DeleteMapping("/{clubId}/unfollow")
    public ResponseEntity<Void> unfollow(@PathVariable UUID clubId) {
        followerService.unfollowClub(clubId);
        return ResponseEntity.ok().build();
    }

    // @GetMapping("/my-followed")
    // public ResponseEntity<List<FollowerResponse>> myFollowedClubs() {
    // return ResponseEntity.ok(followerService.getMyFollowedClubs());
    // }
}
