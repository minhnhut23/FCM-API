package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.CreateTransactionRequest;
import com.project.fcm.club_service.dtos.responses.TransactionResponse;

import java.util.UUID;

public interface FundService {
    TransactionResponse createTransaction(CreateTransactionRequest request, UUID clubId, UUID userId);
}
