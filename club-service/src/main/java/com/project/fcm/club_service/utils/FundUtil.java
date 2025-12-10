package com.project.fcm.club_service.utils;

import com.project.fcm.club_service.dtos.responses.MoneyParseResponse;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class FundUtil {

    private static final String ACCOUNT_NUMBER_REGEX = "^[0-9]{8,15}$";
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile(ACCOUNT_NUMBER_REGEX);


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

    public static String validateAccountNumberStructure(String accountNumber) {

        // 1. Kiểm tra Rỗng/Null (Rất quan trọng)
        if (!StringUtils.hasText(accountNumber)) {
            return "Account number cannot be null";
        }

        // 2. Kiểm tra Độ dài và Ký tự (Chỉ chứa số)
        if (!ACCOUNT_NUMBER_PATTERN.matcher(accountNumber).matches()) {
            return "Account numbers must be characters, and be between 8 and 15 digits.";
        }

        return null;
    }
}
