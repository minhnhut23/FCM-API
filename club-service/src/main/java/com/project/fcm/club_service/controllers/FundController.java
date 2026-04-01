package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.requests.ConfirmMemberFundRequest;
import com.project.fcm.club_service.dtos.requests.CreateTransactionRequest;
import com.project.fcm.club_service.dtos.requests.UpdateTransactionRequest;
import com.project.fcm.club_service.dtos.requests.UpdateTreasurerBankInfoRequest;
import com.project.fcm.club_service.dtos.responses.ErrorResponse;
import com.project.fcm.club_service.services.FundService;
import com.project.fcm.club_service.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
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

    @GetMapping()
    public ResponseEntity<?> getFund(@PathVariable UUID clubId) {
        try {
            return ResponseEntity.ok(fundService.getFund(clubId));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/transaction")
    public ResponseEntity<?> getTransaction(@PathVariable UUID clubId,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        try {
            return ResponseEntity.ok(fundService.getTransaction(page, size, clubId));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/{transactionId}")
    public ResponseEntity<?> updateTransaction(Authentication auth,
                                               @RequestBody UpdateTransactionRequest request,
                                               @PathVariable UUID clubId,
                                               @PathVariable UUID transactionId) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(fundService.updateTransaction(request, clubId, UUID.fromString(userId), transactionId));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @DeleteMapping("/{transactionId}")
    public ResponseEntity<?> deleteTransaction(Authentication auth,
                                               @PathVariable UUID clubId,
                                               @PathVariable UUID transactionId) {
        try {
            String userId = (String) auth.getPrincipal();
            fundService.deleteTransaction(clubId, UUID.fromString(userId), transactionId);
            return ResponseEntity.ok("Delete successfully!");
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/audit-log")
    public ResponseEntity<?> getAuditLog(@PathVariable UUID clubId,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        try {
            return ResponseEntity.ok(fundService.getAuditLog(page, size, clubId));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PostMapping("/notify")
    public ResponseEntity<?> notifyFund(@PathVariable UUID clubId,
                                         Authentication auth) {
        try {
            String userId = (String) auth.getPrincipal();
            fundService.notifyFund(clubId, UUID.fromString(userId));
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/bank-info")
    public ResponseEntity<?> updateBankInfo(@PathVariable UUID clubId,
                                            Authentication auth,
                                            @RequestBody UpdateTreasurerBankInfoRequest request){
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(fundService.updateBankInfo(request, clubId, UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/bank-info")
    public ResponseEntity<?> getBankInfo(@PathVariable UUID clubId,
                                         Authentication auth){
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(fundService.getBankInfo(clubId, UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/request-confirm")
    public ResponseEntity<?> requestConfirmFund(@PathVariable UUID clubId,
                                                Authentication auth) {
        try {
            String userId = (String) auth.getPrincipal();
            fundService.sendConfirmationFundRequest(clubId, UUID.fromString(userId));
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/members")
    public ResponseEntity<?> getMemberFundStatus(@PathVariable UUID clubId,
                                                 Authentication auth,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 @RequestParam(required = false) String semester,
                                                 @RequestParam(required = false) Integer year) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(fundService.getMemberFundStatus(page, size, clubId, UUID.fromString(userId), semester, year));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/confirm")
    public ResponseEntity<?> confirmFund(@PathVariable UUID clubId,
                                         Authentication auth,
                                         @RequestBody ConfirmMemberFundRequest request){
        try {
            String userId = (String) auth.getPrincipal();
            fundService.confirmFund(clubId, UUID.fromString(userId), request.getFundMemberId());
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUserFundStatus(@PathVariable UUID clubId,
                                         Authentication auth){
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(fundService.getCurrentMemberFundStatus(clubId, UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/permission/treasurer")
    public ResponseEntity<?> isPresident(@PathVariable UUID clubId,
                                               Authentication auth) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(fundService.isTreasurerOfClub(clubId, UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }
}
