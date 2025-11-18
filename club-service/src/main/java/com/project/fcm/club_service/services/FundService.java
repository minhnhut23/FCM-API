package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.CreateTransactionRequest;
import com.project.fcm.club_service.dtos.requests.UpdateTransactionRequest;
import com.project.fcm.club_service.dtos.requests.UpdateTreasurerBankInfoRequest;
import com.project.fcm.club_service.dtos.responses.AuditLogResponse;
import com.project.fcm.club_service.dtos.responses.FundResponse;
import com.project.fcm.club_service.dtos.responses.TransactionResponse;
import com.project.fcm.club_service.dtos.responses.TreasurerBankInfoResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface FundService {
    TransactionResponse createTransaction(CreateTransactionRequest request, UUID clubId, UUID userId);
    FundResponse getFund(UUID clubId);
    Page<TransactionResponse> getTransaction(int page, int size, UUID clubId);
    TransactionResponse updateTransaction(UpdateTransactionRequest request, UUID clubId, UUID userId, UUID transactionId);
    void deleteTransaction(UUID clubId, UUID userId, UUID transactionId);
    Page<AuditLogResponse> getAuditLog(int page, int size, UUID clubId);
    void notifyFund(UUID clubId, UUID userId);
    TreasurerBankInfoResponse updateBankInfo(UpdateTreasurerBankInfoRequest request, UUID clubId, UUID userId);
    TreasurerBankInfoResponse getBankInfo(UUID clubId, UUID userId);
}
