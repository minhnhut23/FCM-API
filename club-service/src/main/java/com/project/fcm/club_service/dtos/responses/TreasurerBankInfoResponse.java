package com.project.fcm.club_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class TreasurerBankInfoResponse {
    private String bank;

    private String bankCode;

    private String accountNumber;

    private String accountName;

    private BigDecimal money;

    private String content;
}
