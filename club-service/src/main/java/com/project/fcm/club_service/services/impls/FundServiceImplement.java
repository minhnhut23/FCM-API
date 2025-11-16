package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.CreateTransactionRequest;
import com.project.fcm.club_service.dtos.responses.FundResponse;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.List;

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

    @Override
    public FundResponse getFund(UUID clubId) {


        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));

        ClubFund fund = fundRepository.findByClub(club)
                .orElseGet(() -> {
                    ClubFund newFund = ClubFund.builder()
                            .club(club)
                            .totalUnpaidMembers(0)
                            .build();
                    return fundRepository.save(newFund);
                });

        List<FundTransaction> transactionList =
                transactionRepository.findByFundOrderByCreatedAtDesc(fund);


        return FundMapper.toFundResponse(club, fund, transactionList);
    }

    @Override
    public Page<TransactionResponse> getTransaction(int page, int size, UUID clubId) {

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found"));

        ClubFund fund = fundRepository.findByClub(club)
                .orElseThrow(() -> new RuntimeException("Fund not found"));

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<FundTransaction> paged = transactionRepository.findByFund(fund, pageable);

        return paged.map(FundMapper::toTransactionResponse);
    }
}
