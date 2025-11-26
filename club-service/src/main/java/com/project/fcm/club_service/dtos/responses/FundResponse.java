package com.project.fcm.club_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
public class FundResponse {
    private UUID clubId;

    private UUID fundId;

    private Integer membersNotPayYet;

    private BigDecimal percentageMembersNotPayYet;

    private BigDecimal currentBalance;

    private BigDecimal totalExpense;

    private BigDecimal totalIncomeSemester;

    private BigDecimal totalExpenseSemester;

    private BigDecimal monthExpenseSemester;
}
