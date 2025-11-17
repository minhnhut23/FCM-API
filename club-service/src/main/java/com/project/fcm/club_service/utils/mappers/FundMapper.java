package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.FundResponse;
import com.project.fcm.club_service.dtos.responses.TransactionResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubFund;
import com.project.fcm.club_service.models.FundTransaction;
import com.project.fcm.club_service.models.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

public class FundMapper {
    public static TransactionResponse toTransactionResponse(FundTransaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setContent(transaction.getContent());

        if (transaction.getType().equals(TransactionType.EXPENSE)){
            response.setMoney("-" + transaction.getAmount().toString());
            response.setType(TransactionType.EXPENSE);
        } else if (transaction.getType().equals(TransactionType.INCOME)) {
            response.setMoney("+" + transaction.getAmount().toString());
            response.setType(TransactionType.INCOME);
        }

        response.setCreatedAt(transaction.getUpdatedAt());

        return response;
    }

    public static FundResponse toFundResponse(Club club, ClubFund fund, List<FundTransaction> transactions) {

        // Tính current balance
        BigDecimal currentBalance = transactions.stream()
                .map(t ->
                        t.getType() == TransactionType.INCOME
                                ? t.getAmount()
                                : t.getAmount().negate()
                )
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Tính tổng thu
        BigDecimal totalIncome = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(FundTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        // Tính tổng chi
        BigDecimal totalExpense = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(FundTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        // Chi trong tháng hiện tại
        YearMonth now = YearMonth.now();

        BigDecimal monthExpense = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .filter(t -> {
                    LocalDateTime created = t.getCreatedAt();
                    return created.getYear() == now.getYear()
                            && created.getMonthValue() == now.getMonthValue();
                })
                .map(FundTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new FundResponse(
                club.getId(),
                fund.getId(),
                currentBalance,
                totalIncome,
                totalExpense,
                monthExpense
        );
    }
}
