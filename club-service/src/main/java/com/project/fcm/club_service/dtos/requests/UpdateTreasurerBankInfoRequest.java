package com.project.fcm.club_service.dtos.requests;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateTreasurerBankInfoRequest {
    private String bank;

    private String accountName;

    private String accountNumber;

    private BigDecimal money;
}
