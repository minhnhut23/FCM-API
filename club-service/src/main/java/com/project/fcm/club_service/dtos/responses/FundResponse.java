package com.project.fcm.club_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
public class FundResponse {
    private UUID clubId;

    private UUID fundId;

    private BigDecimal currentBalance;

    private BigDecimal totalIncomePeriod;

    private BigDecimal totalExpensePeriod;

    private BigDecimal monthExpensePeriod;
}
