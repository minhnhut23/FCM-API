package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.*;
import com.project.fcm.club_service.models.*;
import com.project.fcm.club_service.models.enums.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public class FundMapper {
    public static TransactionResponse toTransactionResponse(FundTransaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setContent(transaction.getContent());

        if (transaction.getType().equals(TransactionType.EXPENSE)) {
            response.setMoney("-" + transaction.getAmount().toString());
            response.setType(TransactionType.EXPENSE);
        } else if (transaction.getType().equals(TransactionType.INCOME)) {
            response.setMoney("+" + transaction.getAmount().toString());
            response.setType(TransactionType.INCOME);
        }

        response.setCreatedAt(transaction.getCreatedAt());

        return response;
    }

    public static FundResponse toFundResponse(Club club, ClubFund fund, List<FundTransaction> transactions, List<FundSemesterMemberStatus> statusList) {

        int totalMembers = statusList.size();

        int membersNotPayYet = (int) statusList.stream()
                .filter(s -> !Boolean.TRUE.equals(s.getConfirmed()))
                .count();

        BigDecimal percentageMembersNotPayYet =
                totalMembers == 0
                        ? BigDecimal.ZERO
                        : BigDecimal.valueOf(membersNotPayYet * 100.0 / totalMembers)
                        .setScale(2, RoundingMode.HALF_UP);

        // Tính current balance
        BigDecimal currentBalance = transactions.stream()
                .map(t ->
                        t.getType() == TransactionType.INCOME
                                ? t.getAmount()
                                : t.getAmount().negate()
                )
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<FundTransaction> activeTx = transactions.stream()
                .filter(t -> !Boolean.TRUE.equals(t.getIsDeleted()))
                .toList();

        // Tính tổng thu
        BigDecimal totalIncome = activeTx.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(FundTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        // Tính tổng chi
        BigDecimal totalExpense = activeTx.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(FundTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        // Chi trong tháng hiện tại
//        YearMonth now = YearMonth.now();
//
//        BigDecimal monthExpense = transactions.stream()
//                .filter(t -> t.getType() == TransactionType.EXPENSE)
//                .filter(t -> {
//                    LocalDateTime created = t.getCreatedAt();
//                    return created.getYear() == now.getYear()
//                            && created.getMonthValue() == now.getMonthValue();
//                })
//                .map(FundTransaction::getAmount)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new FundResponse(
                club.getId(),
                fund.getId(),
                membersNotPayYet,
                percentageMembersNotPayYet,
                currentBalance,
                totalExpense,
                totalIncome
        );
    }

    public static AuditLogResponse toAuditResponse(FundTransactionAudit a) {
        AuditLogResponse res = new AuditLogResponse();
        res.setId(a.getId());
        res.setTransactionId(a.getTransaction().getId());
        res.setAction(a.getAction());

        res.setOldAmount(a.getOldAmount());
        res.setOldContent(a.getOldContent());
        res.setOldType(a.getOldType());

        res.setNewAmount(a.getNewAmount());
        res.setNewContent(a.getNewContent());
        res.setNewType(a.getNewType());

        res.setUpdatedAt(a.getUpdatedAt());

        return res;
    }

    public static TreasurerBankInfoResponse toBankInfoResponse(TreasurerBankInfo t, String content) {

        if (t == null) {
            return new TreasurerBankInfoResponse(null, null, null, null, null, content);
        }

        TreasurerBankInfoResponse res = new TreasurerBankInfoResponse();
        res.setBank(t.getBank());
        res.setBankCode(t.getBankCode());
        res.setAccountName(t.getAccountName());
        res.setAccountNumber(t.getAccountNumber());
        res.setMoney(t.getMoney());
        res.setContent(content);
        return res;
    }

    public static MemberFundStatusResponse toMemberFundStatusResponse(FundSemesterMemberStatus st,
                                                              Member m,
                                                              UUID clubId) {
        MemberFundStatusResponse res = new MemberFundStatusResponse();

        res.setId(st.getId());
        res.setClubId(clubId);
        res.setUserId(m.getUserId());
        res.setUserName(m.getName());
        res.setCode(m.getCode());

        res.setAmount(st.getAmount() != null ? "+" + st.getAmount()  : "0");
        res.setIsRequested(st.getRequested());
        res.setIsConfirm(st.getConfirmed());
        res.setConfirmDate(st.getCreatedAt());

        return res;
    }
}
