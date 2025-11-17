package com.project.fcm.club_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateTransactionRequest {
    private String content;
    private String moneyInput;
}
