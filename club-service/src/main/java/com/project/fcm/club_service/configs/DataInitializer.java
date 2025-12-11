package com.project.fcm.club_service.configs;

import com.project.fcm.club_service.clients.UserClientNoAuth;
import com.project.fcm.club_service.dtos.responses.MoneyParseResponse;
import com.project.fcm.club_service.dtos.responses.UserResponse;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.models.*;
import com.project.fcm.club_service.models.enums.AuditAction;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.models.enums.TransactionType;
import com.project.fcm.club_service.repositories.*;
import com.project.fcm.club_service.seed.ClubData;
import com.project.fcm.club_service.services.FundService;
import com.project.fcm.club_service.utils.FundUtil;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@AllArgsConstructor
@Configuration
public class DataInitializer {

    private final UserClientNoAuth userClient;

    @Bean
    CommandLineRunner initData(ClubRoleRepository roleRepository,
                               ClubRepository clubRepository,
                               MemberRepository memberRepository,
                               ClubFundRepository clubFundRepository,
                               ConversationSender conversationSender,
                               FundTransactionRepository transactionRepository,
                               FundService fundService) {
        return args -> {
            List<String> defaultRoles = List.of(
                    "President", "Vice President", "Treasurer", "Member");

            for (String roleName : defaultRoles) {
                roleRepository.findByNameIgnoreCase(roleName)
                        .orElseGet(() -> {
                            System.out.println("add " + roleName);
                            return roleRepository.save(new ClubRole(roleName));
                        });
            }

            ClubData.sampleClubs().forEach(req -> {
                if (clubRepository.existsByNameIgnoreCase(req.getName())) {
                    System.out.println("Club: " + req.getName() + " already exists, skipping.");
                } else {
                    Club club = new Club();
                    club.setName(req.getName());
                    club.setIntroduction(req.getIntroduction());
                    club.setStatus(ClubStatus.ACTIVE);
                    club.setAvatarUrl(req.getAvatarUrl());
                    club.setBackgroundUrl(req.getBackgroundUrl());

                    clubRepository.save(club);
                    ClubFund fund = new ClubFund();
                    fund.setClub(club);
                    clubFundRepository.save(fund);

                    System.out.println("Create Club Successfully!");

                    req.getMembers().forEach(m -> {
                        UserResponse user = userClient.getUserByEmail(m.getEmail());
                        ClubRole role = roleRepository.findByNameIgnoreCase(m.getRole())
                                .orElseThrow(() -> new RuntimeException("Role not found"));

                        if (memberRepository.existsByUserIdAndClubId(user.getId(), club.getId())) {
                            System.out.println("User " + user.getName() + " already exist in club: " + club.getName());
                        } else {
                            Member member = new Member();
                            member.setClub(club);
                            member.setUserId(user.getId());
                            member.setClubRole(role);
                            member.setName(user.getName());
                            member.setCode(user.getCode());
                            member.setStatus(MemberStatus.ACTIVE);

                            memberRepository.save(member);
                            System.out.println(
                                    "Add user " + user.getName() + " to club " + club.getName() + " successfully!");
                        }
                    });

                    List<UUID> userIds = memberRepository.findByClub(club)
                            .stream()
                            .map(Member::getUserId)
                            .collect(Collectors.toList());

                    conversationSender.sendCreateConversationRequest(
                            club.getName(),
                            club.getAvatarUrl(),
                            userIds);

                    req.getTransactions().forEach(f -> {
                        if(transactionRepository.existsByContentAndFund_Club(f.getContent(), club)) {
                            System.out.println(f.getContent() + " already exist in club: " + club.getName());
                        } else {

                            MoneyParseResponse money = FundUtil.parseMoneyInput(f.getMoneyInput());

                            FundTransaction transaction = new FundTransaction();

                            transaction.setFund(fund);
                            transaction.setContent(f.getContent());
                            if (money.getSign().equals("-")) {
                                transaction.setType(TransactionType.EXPENSE);
                                transaction.setAmount(money.getAmount());
                            }
                            if (money.getSign().equals("+")) {
                                transaction.setType(TransactionType.INCOME);
                                transaction.setAmount(money.getAmount());
                            }

                            transaction = transactionRepository.save(transaction);

                            fundService.saveAudit(null, transaction, AuditAction.CREATE);
                        }
                    });
                }
            });

            System.out.println("✔ Sample clubs initialized.");
        };
    }
}
