package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.CreateTransactionRequest;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.FundService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/clubs/{clubId}/fund")
@RequiredArgsConstructor
public class FundController {

    private final FundService fundService;

    @PostMapping("/create")
    public ResponseEntity<?> createTransaction(Authentication auth,
                                               @RequestBody CreateTransactionRequest request,
                                               @PathVariable UUID clubId) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(fundService.createTransaction(request, clubId, UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }
}
