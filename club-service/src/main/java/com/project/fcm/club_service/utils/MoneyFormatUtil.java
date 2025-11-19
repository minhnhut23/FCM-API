package com.project.fcm.club_service.utils;

import com.project.fcm.club_service.dtos.responses.MoneyParseResponse;

import java.math.BigDecimal;

public class MoneyFormatUtil {

    public static MoneyParseResponse parseMoneyInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new RuntimeException("Money input cannot be empty");
        }

        String raw = input.trim();

        // Nếu không có dấu → thêm +
        if (!raw.startsWith("+") && !raw.startsWith("-")) {
            raw = "+" + raw;
        }

        // Validate format
        if (!raw.matches("^[+-]?\\d+(\\.\\d+)?$")) {
            throw new RuntimeException("Money input must be a number with optional + or -");
        }

        // Tách dấu và số
        String sign = raw.substring(0, 1);
        BigDecimal amount = new BigDecimal(raw.substring(1)); // luôn là số dương

        return new MoneyParseResponse(sign, amount);
    }
}
