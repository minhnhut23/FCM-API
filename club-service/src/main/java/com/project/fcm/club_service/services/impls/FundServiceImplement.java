package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.CreateTransactionRequest;
import com.project.fcm.club_service.dtos.requests.UpdateTransactionRequest;
import com.project.fcm.club_service.dtos.requests.UpdateTreasurerBankInfoRequest;
import com.project.fcm.club_service.dtos.responses.*;
import com.project.fcm.club_service.messaging.NotificationSender;
import com.project.fcm.club_service.models.*;
import com.project.fcm.club_service.models.enums.AuditAction;
import com.project.fcm.club_service.models.enums.TransactionType;
import com.project.fcm.club_service.repositories.*;
import com.project.fcm.club_service.services.FundService;
import com.project.fcm.club_service.utils.FundUtil;
import com.project.fcm.club_service.utils.mappers.FundMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FundServiceImplement implements FundService {

        private final FundTransactionRepository transactionRepository;
        private final ClubFundRepository fundRepository;
        private final FundTransactionAuditRepository auditRepository;
        private final ClubRepository clubRepository;
        private final MemberRepository memberRepository;
        private final ClubSemesterNotificationRepository notificationRepository;
        private final NotificationSender notificationSender;
        private final TreasurerBankInfoRepository bankInfoRepository;
        private final FundSemesterMemberStatusRepository fundStatusRepository;

        @Override
        @Transactional
        public TransactionResponse createTransaction(CreateTransactionRequest request, UUID clubId, UUID userId) {

                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found!"));

                Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
                                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

                if (!member.getClubRole().getName().equalsIgnoreCase("Treasurer")) {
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

                MoneyParseResponse money = FundUtil.parseMoneyInput(request.getMoneyInput());

                FundTransaction transaction = new FundTransaction();
                transaction.setFund(fund);
                transaction.setContent(request.getContent());
                if (money.getSign().equals("-")) {
                        transaction.setType(TransactionType.EXPENSE);
                        transaction.setAmount(money.getAmount());
                }
                if (money.getSign().equals("+")) {
                        transaction.setType(TransactionType.INCOME);
                        transaction.setAmount(money.getAmount());
                }

                transaction = transactionRepository.save(transaction);

                saveAudit(null, transaction, AuditAction.CREATE);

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
                                                        .build();
                                        return fundRepository.save(newFund);
                                });

                List<FundTransaction> transactionList = transactionRepository.findByFundOrderByCreatedAtDesc(fund);

                String semester = currentSemester();
                int year = LocalDate.now().getYear();

                List<FundSemesterMemberStatus> statuses = fundStatusRepository.findByClubAndSemesterAndYear(club,
                                semester,
                                year);

                return FundMapper.toFundResponse(club, fund, transactionList, statuses);
        }

        @Override
        public Page<TransactionResponse> getTransaction(int page, int size, UUID clubId) {

                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found"));

                ClubFund fund = fundRepository.findByClub(club)
                                .orElseThrow(() -> new RuntimeException("Fund not found"));

                Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

                Page<FundTransaction> paged = transactionRepository.findByFundAndIsDeletedFalse(fund, pageable);

                return paged.map(FundMapper::toTransactionResponse);
        }

        @Override
        @Transactional
        public TransactionResponse updateTransaction(UpdateTransactionRequest request, UUID clubId, UUID userId,
                        UUID transactionId) {

                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found!"));

                Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
                                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

                if (!member.getClubRole().getName().equalsIgnoreCase("Treasurer")) {
                        throw new RuntimeException("Invalid Role");
                }

                FundTransaction oldTransaction = transactionRepository.findById(transactionId)
                                .orElseThrow(() -> new RuntimeException("Transaction not found!"));

                FundTransaction newTransaction = oldTransaction;
                if (!request.getMoneyInput().isEmpty()) {
                        MoneyParseResponse money = FundUtil.parseMoneyInput(request.getMoneyInput());
                        newTransaction.setContent(request.getContent());
                        if (money.getSign().equals("-")) {
                                newTransaction.setType(TransactionType.EXPENSE);
                                newTransaction.setAmount(money.getAmount());
                        }
                        if (money.getSign().equals("+")) {
                                newTransaction.setType(TransactionType.INCOME);
                                newTransaction.setAmount(money.getAmount());
                        }
                }
                if (!request.getContent().isEmpty())
                        newTransaction.setContent(request.getContent());

                transactionRepository.save(newTransaction);

                saveAudit(oldTransaction, newTransaction, AuditAction.UPDATE);

                return FundMapper.toTransactionResponse(newTransaction);
        }

        @Override
        @Transactional
        public void deleteTransaction(UUID clubId, UUID userId, UUID transactionId) {
                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found!"));

                Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
                                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

                if (!member.getClubRole().getName().equalsIgnoreCase("Treasurer")) {
                        throw new RuntimeException("Invalid Role");
                }

                FundTransaction transaction = transactionRepository.findById(transactionId)
                                .orElseThrow(() -> new RuntimeException("Transaction not found!"));

                transaction.setIsDeleted(true);

                transactionRepository.save(transaction);

                saveAudit(transaction, null, AuditAction.DELETE);

        }

        @Override
        public Page<AuditLogResponse> getAuditLog(int page, int size, UUID clubId) {

                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found!"));

                Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

                Page<FundTransactionAudit> audits = auditRepository.findByTransaction_Fund_ClubOrderByCreatedAtDesc(
                                club,
                                pageable);

                return audits.map(FundMapper::toAuditResponse);
        }

        @Override
        @Transactional
        public void notifyFund(UUID clubId, UUID userId) {
                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found!"));

                Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
                                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

                if (!member.getClubRole().getName().equalsIgnoreCase("Treasurer")) {
                        throw new RuntimeException("Invalid Role");
                }

                TreasurerBankInfo bankInfo = bankInfoRepository
                                .findByTreasurer(member)
                                .orElseThrow(
                                                () -> new RuntimeException(
                                                                "You need to update your bank info before notify to the other"));

                String semester = currentSemester();
                int year = LocalDate.now().getYear();

                if (notificationRepository.existsByClubFund_ClubAndSemesterAndYear(club, semester, year)) {
                        throw new RuntimeException("This semester has already been notified.");
                } else {
                        List<Member> members = memberRepository.findByClub(club);
                        for (Member m : members) {

                                FundSemesterMemberStatus status = fundStatusRepository
                                                .findByClubAndMemberAndSemesterAndYear(club, m, semester, year)
                                                .orElseGet(() -> {
                                                        FundSemesterMemberStatus st = new FundSemesterMemberStatus();
                                                        st.setClub(club);
                                                        st.setMember(m);
                                                        st.setSemester(semester);
                                                        st.setYear(year);
                                                        st.setRequested(false);
                                                        st.setConfirmed(false);
                                                        return st;
                                                }

                                                );
                                fundStatusRepository.save(status);

                                notificationSender.sendNotification(
                                                m.getUserId(),
                                                "Club " + club.getName() + " announced new semester fund payment: "
                                                                + semester + year,
                                                "");
                        }

                        ClubSemesterNotification notification = new ClubSemesterNotification();
                        notification.setClubFund(club.getFund());
                        notification.setSemester(semester);
                        notification.setYear(year);
                        notificationRepository.save(notification);
                }
        }

        @Override
        @Transactional
        public TreasurerBankInfoResponse updateBankInfo(UpdateTreasurerBankInfoRequest request, UUID clubId,
                        UUID userId) {

                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found!"));

                Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
                                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

                if (!member.getClubRole().getName().equalsIgnoreCase("Treasurer")) {
                        throw new RuntimeException("Invalid Role");
                }

                TreasurerBankInfo bankInfo = bankInfoRepository
                                .findByTreasurer(member)
                                .orElseGet(() -> {
                                        TreasurerBankInfo info = new TreasurerBankInfo();
                                        info.setTreasurer(member);
                                        return info;
                                });

                if (!request.getBank().isEmpty()) {
                        bankInfo.setBank(request.getBank());
                        bankInfo.setBankCode(request.getBankCode());
                }
                if (!request.getAccountName().isEmpty())
                        bankInfo.setAccountName(request.getAccountName());

                String structureError = FundUtil.validateAccountNumberStructure(request.getAccountNumber());

                if (structureError != null) {
                        throw new RuntimeException(structureError);
                }

                bankInfo.setAccountNumber(request.getAccountNumber());

                if (request.getMoney() != null && request.getMoney().compareTo(BigDecimal.ZERO) > 0)
                        bankInfo.setMoney(request.getMoney());

                TreasurerBankInfo saved = bankInfoRepository.save(bankInfo);

                return FundMapper.toBankInfoResponse(saved, null);
        }

        @Override
        public TreasurerBankInfoResponse getBankInfo(UUID clubId, UUID userId) {
                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found!"));

                Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
                                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

                TreasurerBankInfo bankInfo = bankInfoRepository
                                .findByTreasurer_Club(club)
                                .orElse(null);

                return FundMapper.toBankInfoResponse(bankInfo,
                                club.getName() + " - " + member.getName() + " - " + member.getCode());
        }

        @Override
        public void sendConfirmationFundRequest(UUID clubId, UUID userId) {
                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found!"));

                Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
                                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

                String semester = currentSemester();
                int year = LocalDate.now().getYear();

                FundSemesterMemberStatus status = fundStatusRepository
                                .findByClubAndMemberAndSemesterAndYear(club, member, semester, year)
                                .orElseThrow(() -> new RuntimeException("Your club's treasurer has not notify yet!"));

                if (status.getConfirmed()) {
                        throw new RuntimeException("You already have paid the fund");
                }

                if (status.getRequested()) {
                        throw new RuntimeException("You already have sent request to confirm");
                }

                status.setRequested(true);
                fundStatusRepository.save(status);

                Member treasurer = memberRepository.findByClubAndClubRole_Priority(club, 2)
                                .orElseThrow(() -> new RuntimeException("There is no treasurer in your club"));

                notificationSender.sendNotification(
                                treasurer.getUserId(),
                                member.getName() + " has requested confirmation for fund payment.",
                                "");

        }

        @Override
        @Transactional
        public void confirmFund(UUID clubId, UUID userId, UUID fundStatusId) {
                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found!"));

                Member treasurer = memberRepository.findByUserIdAndClubId(userId, clubId)
                                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

                if (!treasurer.getClubRole().getName().equalsIgnoreCase("Treasurer")) {
                        throw new RuntimeException("Invalid Role");
                }

                FundSemesterMemberStatus fundStatus = fundStatusRepository.findById(fundStatusId)
                                .orElseThrow(() -> new RuntimeException("Member's fund not found!"));

                fundStatus.setConfirmed(true);
                fundStatusRepository.save(fundStatus);

                ClubFund fund = fundRepository.findByClub(club)
                                .orElseGet(() -> {
                                        ClubFund newFund = new ClubFund();
                                        newFund.setClub(club);
                                        return fundRepository.save(newFund);
                                });

                TreasurerBankInfo bankInfo = bankInfoRepository
                                .findByTreasurer(treasurer)
                                .orElseThrow(() -> new RuntimeException("You need to update your bank info"));

                System.out.println("=============================== " + bankInfo.getMoney().toString());
                MoneyParseResponse money = FundUtil.parseMoneyInput(bankInfo.getMoney().toString());

                FundTransaction transaction = new FundTransaction();
                transaction.setFund(fund);
                transaction.setContent(fundStatus.getMember().getName() + " đóng tiền quỹ");
                if (money.getSign().equals("-")) {
                        transaction.setType(TransactionType.EXPENSE);
                        transaction.setAmount(money.getAmount());
                }
                if (money.getSign().equals("+")) {
                        transaction.setType(TransactionType.INCOME);
                        transaction.setAmount(money.getAmount());
                }

                transaction = transactionRepository.save(transaction);

                saveAudit(null, transaction, AuditAction.CREATE);

                notificationSender.sendNotification(
                                fundStatus.getMember().getUserId(),
                                "Your fund payment has been confirmed.",
                                "");
        }

        @Override
        public Page<MemberFundStatusResponse> getMemberFundStatus(int page, int size, UUID clubId, UUID userId) {

                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found!"));

                Member treasurer = memberRepository.findByUserIdAndClubId(userId, clubId)
                                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

                if (!treasurer.getClubRole().getName().equalsIgnoreCase("Treasurer")) {
                        throw new RuntimeException("Invalid Role");
                }

                String semester = currentSemester();
                int year = LocalDate.now().getYear();

                List<Member> members = memberRepository.findByClub(club);

                List<FundSemesterMemberStatus> statuses = fundStatusRepository.findByClubAndSemesterAndYear(club,
                                semester,
                                year);

                Map<UUID, FundSemesterMemberStatus> statusMap = statuses.stream()
                                .collect(Collectors.toMap(
                                                s -> s.getMember().getId(),
                                                s -> s));

                TreasurerBankInfo bankInfo = bankInfoRepository
                                .findByTreasurer(treasurer)
                                .orElseThrow(() -> new RuntimeException("You need to update your bank info"));

                List<MemberFundStatusResponse> list = members.stream()
                                .map(m -> FundMapper.toMemberFundStatusResponse(
                                                statusMap.get(m.getId()),
                                                m,
                                                clubId,
                                                bankInfo.getMoney()))
                                .collect(Collectors.toList());

                Pageable pageable = PageRequest.of(page, size);
                return new PageImpl<>(list, pageable, list.size());
        }

        @Override
        public MemberFundStatusResponse getCurrentMemberFundStatus(UUID clubId, UUID userId) {

                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found!"));

                Member me = memberRepository.findByUserIdAndClubId(userId, clubId)
                                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

                String semester = currentSemester();
                int year = LocalDate.now().getYear();

                FundSemesterMemberStatus status = fundStatusRepository
                                .findByClubAndMemberAndSemesterAndYear(club, me, semester, year)
                                .orElseThrow(() -> new RuntimeException("Your club's treasurer has not notify yet!"));

                Member treasurer = memberRepository
                                .findByClubAndClubRole_Priority(club, 2)
                                .orElseThrow(() -> new RuntimeException("There is no treasurer in your club"));

                TreasurerBankInfo bankInfo = bankInfoRepository
                                .findByTreasurer(treasurer)
                                .orElseThrow(() -> new RuntimeException("You need to update your bank info"));

                return FundMapper.toMemberFundStatusResponse(status, me, clubId, bankInfo.getMoney());
        }

        @Override
        @Transactional
        public void saveAudit(FundTransaction oldTransaction, FundTransaction newTransaction, AuditAction action) {

                FundTransactionAudit audit = new FundTransactionAudit();

                if (action.equals(AuditAction.CREATE)) {

                        audit.setTransaction(newTransaction);

                        audit.setNewAmount(newTransaction.getAmount());
                        audit.setNewContent(newTransaction.getContent());
                        audit.setNewType(newTransaction.getType());

                        audit.setAction(action);

                        auditRepository.save(audit);

                } else if (action.equals(AuditAction.UPDATE)) {

                        audit.setTransaction(newTransaction);

                        audit.setNewAmount(newTransaction.getAmount());
                        audit.setNewContent(newTransaction.getContent());
                        audit.setNewType(newTransaction.getType());

                        audit.setOldAmount(oldTransaction.getAmount());
                        audit.setOldContent(oldTransaction.getContent());
                        audit.setOldType(oldTransaction.getType());

                        audit.setAction(action);

                        auditRepository.save(audit);

                } else if (action.equals(AuditAction.DELETE)) {
                        audit.setTransaction(oldTransaction);

                        audit.setOldAmount(oldTransaction.getAmount());
                        audit.setOldContent(oldTransaction.getContent());
                        audit.setOldType(oldTransaction.getType());

                        audit.setAction(action);

                        auditRepository.save(audit);
                }

        }

        private String currentSemester() {
                int month = LocalDate.now().getMonthValue();
                if (month >= 1 && month <= 4) {
                        return "Spring";
                } else if (month <= 8) {
                        return "Summer";
                } else {
                        return "Fall";
                }
        }
}
