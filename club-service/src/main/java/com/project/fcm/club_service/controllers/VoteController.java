package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.CreateVoteRequest;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.VoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/clubs/{clubId}/votes")
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;

    @PostMapping
    public ResponseEntity<?> createVote(Authentication auth,
                                        @RequestBody CreateVoteRequest request,
                                        @PathVariable UUID clubId) {
        try {
            String userId = (String) auth.getPrincipal();
            System.out.println("userId = " + userId);
            System.out.println("clubId = " + clubId);
            System.out.println("request = " + request);
            return ResponseEntity.ok(voteService.createVote(request, UUID.fromString(userId), clubId));
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }
}
