package com.project.fcm.club_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class MoneyParseResponse {
    private String sign;   // "+" / "-"
    private BigDecimal amount;
}
