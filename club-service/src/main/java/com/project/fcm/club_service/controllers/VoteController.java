//package com.project.fcm.club_service.controllers;
//
//import com.project.fcm.club_service.dtos.requests.CreateVoteRequest;
//import com.project.fcm.club_service.dtos.requests.UpdateVoteRequest;
//import com.project.fcm.club_service.dtos.requests.VoteRequest;
//import com.project.fcm.club_service.dtos.responses.ErrorResponse;
//import com.project.fcm.club_service.services.VoteService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/clubs/{clubId}/votes")
//@RequiredArgsConstructor
//public class VoteController {
//
//    private final VoteService voteService;
//
//    @PostMapping
//    public ResponseEntity<?> createVote(Authentication auth,
//                                        @RequestBody CreateVoteRequest request,
//                                        @PathVariable UUID clubId) {
//        try {
//            String userId = (String) auth.getPrincipal();
//            return ResponseEntity.ok(voteService.createVote(request, UUID.fromString(userId), clubId));
//        } catch (RuntimeException ex) {
//            return ResponseEntity
//                    .status(HttpStatus.BAD_REQUEST)
//                    .body(new ErrorResponse(ex.getMessage()));
//        }
//    }
//
//    @GetMapping
//    public ResponseEntity<?> getAllVotesByClub(Authentication auth,
//                                               @PathVariable UUID clubId,
//                                               @RequestParam(defaultValue = "0") int page,
//                                               @RequestParam(defaultValue = "10") int size) {
//        try {
//            String userId = (String) auth.getPrincipal();
//            return ResponseEntity.ok(voteService.getAllVotesByClub(page, size, UUID.fromString(userId), clubId));
//        } catch (RuntimeException ex) {
//            return ResponseEntity
//                    .status(HttpStatus.BAD_REQUEST)
//                    .body(new ErrorResponse(ex.getMessage()));
//        }
//    }
//
//    @GetMapping("/{voteId}")
//    public ResponseEntity<?> getVoteById(Authentication auth,
//                                         @PathVariable UUID clubId,
//                                         @PathVariable UUID voteId) {
//        try {
//            String userId = (String) auth.getPrincipal();
//            return ResponseEntity.ok(voteService.getVoteById(UUID.fromString(userId), clubId, voteId));
//        } catch (RuntimeException ex) {
//            return ResponseEntity
//                    .status(HttpStatus.BAD_REQUEST)
//                    .body(new ErrorResponse(ex.getMessage()));
//        }
//    }
//
//    @PostMapping("/{voteId}/voting")
//    public ResponseEntity<?> voting(Authentication auth,
//                                    @PathVariable UUID clubId,
//                                    @PathVariable UUID voteId,
//                                    @RequestBody VoteRequest request) {
//        try {
//            String userId = (String) auth.getPrincipal();
//            return ResponseEntity.ok(voteService.voting(UUID.fromString(userId), clubId, voteId, request.getOptionId()));
//        } catch (RuntimeException ex) {
//            return ResponseEntity
//                    .status(HttpStatus.BAD_REQUEST)
//                    .body(new ErrorResponse(ex.getMessage()));
//        }
//    }
//
//    @PutMapping("/{voteId}")
//    public ResponseEntity<?> updateVoteQuestion(Authentication auth,
//                                                @PathVariable UUID clubId,
//                                                @PathVariable UUID voteId,
//                                                @RequestBody UpdateVoteRequest request) {
//        try {
//            String userId = (String) auth.getPrincipal();
//            return ResponseEntity.ok(voteService.updateVoteOption(UUID.fromString(userId), clubId, voteId, request));
//        } catch (RuntimeException ex) {
//            return ResponseEntity
//                    .status(HttpStatus.BAD_REQUEST)
//                    .body(new ErrorResponse(ex.getMessage()));
//        }
//    }
//
//}
