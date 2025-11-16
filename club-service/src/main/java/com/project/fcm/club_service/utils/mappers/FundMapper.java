package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.TransactionResponse;
import com.project.fcm.club_service.models.FundTransaction;
import com.project.fcm.club_service.models.enums.TransactionType;

public class FundMapper {
    public static TransactionResponse toTransactionResponse(FundTransaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setContent(transaction.getContent());

        if (transaction.getType().equals(TransactionType.EXPENSE)){
            response.setMoney("-" + transaction.getAmount().toString());
            response.setType(TransactionType.EXPENSE);
        } else if (transaction.getType().equals(TransactionType.INCOME)) {
            response.setMoney("+" + transaction.getAmount().toString());
            response.setType(TransactionType.INCOME);
        }

        response.setCreatedAt(transaction.getCreatedAt());

        return response;
    }
}
