package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.CreateTransactionRequest;
import com.project.fcm.club_service.dtos.responses.MoneyParseResponse;
import com.project.fcm.club_service.dtos.responses.TransactionResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubFund;
import com.project.fcm.club_service.models.FundTransaction;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.enums.TransactionType;
import com.project.fcm.club_service.repositories.*;
import com.project.fcm.club_service.services.FundService;
import com.project.fcm.club_service.utils.MoneyFormatUtil;
import com.project.fcm.club_service.utils.mappers.FundMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FundServiceImplement implements FundService {

    private final FundTransactionRepository transactionRepository;
    private final ClubFundRepository fundRepository;
    private final FundTransactionAuditRepository auditRepository;
    private final ClubRepository clubRepository;
    private final MemberRepository memberRepository;

    @Override
    public TransactionResponse createTransaction(CreateTransactionRequest request, UUID clubId, UUID userId) {

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found!"));

        Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));


        if (!member.getClubRole().getName().equals("treasurer")) {
            throw new RuntimeException("Invalid Role");
        }

        if (request.getContent().isEmpty() || request.getMoneyInput().isEmpty()) {
            throw new RuntimeException("Input can not be null");
        }

        ClubFund fund = fundRepository.findByClub(club)
                .orElseGet(() -> {
                    ClubFund newFund = new ClubFund();
                    newFund.setClub(club);
                    return fundRepository.save(newFund);
                });

        MoneyParseResponse money = MoneyFormatUtil.parseMoneyInput(request.getMoneyInput());

        FundTransaction transaction = new FundTransaction();
        transaction.setFund(fund);
        transaction.setContent(request.getContent());
        if(money.getSign().equals("-")) {
            transaction.setType(TransactionType.EXPENSE);
            transaction.setAmount(money.getAmount());
        }
        if (money.getSign().equals("+")) {
            transaction.setType(TransactionType.INCOME);
            transaction.setAmount(money.getAmount());
        }

        transactionRepository.save(transaction);

        return FundMapper.toTransactionResponse(transaction);
    }
}
