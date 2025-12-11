package com.project.fcm.club_service.configs;

import com.project.fcm.club_service.clients.UserClientNoAuth;
import com.project.fcm.club_service.dtos.requests.SampleVoteAnswerRequest;
import com.project.fcm.club_service.dtos.requests.SampleVoteOptionRequest;
import com.project.fcm.club_service.dtos.requests.VoteOptionRequest;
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

import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
                               FundService fundService,
                               VoteQuestionRepository voteQuestionRepository,
                               VoteOptionRepository optionRepository) {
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
                    if (req.getVotes() != null) {
                        req.getVotes().forEach(v -> {
                            VoteQuestion voteQuestion = new VoteQuestion();

                            if (v.getName() == null || v.getName().isBlank()) {
                                System.err.println("ERROR: Vote Question name cannot be null or blank! Skipping.");
                                return;
                            }

                            voteQuestion.setName(v.getName().trim());
                            voteQuestion.setClub(club);
                            voteQuestion.setIsActive(v.getIsActive() != null ? v.getIsActive() : true);

                            List<SampleVoteOptionRequest> optionRequests = v.getOptions();

                            if (optionRequests == null || optionRequests.size() < 2) {
                                System.err.println("Vote Question '" + v.getName() + "' must have at least 2 options. Skipping.");
                                return;
                            }

                            Set<String> uniqueNames = new HashSet<>();
                            List<SampleVoteOptionRequest> validOptionRequests = optionRequests.stream()
                                    .filter(opt -> {
                                        if (opt.getName() == null || opt.getName().trim().isEmpty()) {
                                            System.err.println("Option name cannot be null or blank! Option skipped.");
                                            return false;
                                        }

                                        String normalizedName = opt.getName().trim().toLowerCase();
                                        if (!uniqueNames.add(normalizedName)) {
                                            System.err.println("Duplicate option name found: " + opt.getName() + ". Option skipped.");
                                            return false;
                                        }
                                        return true;
                                    })
                                    .collect(Collectors.toList());

                            if (validOptionRequests.size() < 2) {
                                System.err.println("After filtering invalid options, Question '" + v.getName() +
                                        "' has less than 2 options. Skipping.");
                                return;
                            }

                            voteQuestionRepository.save(voteQuestion);

                            List<VoteOption> voteOptions = validOptionRequests.stream()
                                    .map(optReq -> {
                                        VoteOption option = new VoteOption();
                                        option.setName(optReq.getName().trim());
                                        option.setQuestion(voteQuestion);

                                        List<SampleVoteAnswerRequest> answerRequests = optReq.getAnswers();

                                        if (answerRequests != null && !answerRequests.isEmpty()) {

                                            List<Vote> voteAnswers = answerRequests.stream()
                                                    .map(ansReq -> {
                                                        Vote answer = new Vote();
                                                        answer.setOption(option);

                                                        Member member = memberRepository
                                                                .findByClubAndNameIgnoreCase(club, ansReq.getUserName())
                                                                .orElse(null);

                                                        if (member == null) {
                                                            System.err.println("WARNING: Member not found for username: " +
                                                                    ansReq.getUserName() + " in club: " + club.getName() + ". Skipping vote.");
                                                            return null;
                                                        }

                                                        answer.setVotedBy(member.getUserId());

                                                        return answer;
                                                    })
                                                    .filter(java.util.Objects::nonNull)
                                                    .collect(Collectors.toList());

                                            option.setVote(voteAnswers);
                                        }

                                        return option;
                                    })
                                    .collect(Collectors.toList());

                            optionRepository.saveAll(voteOptions);

                            System.out.println("SUCCESS: Saved Vote Question: " + voteQuestion.getName() +
                                    " with " + validOptionRequests.size() + " options.");
                        });
                    }
                }
            });

            System.out.println("✔ Sample clubs initialized.");
        };
    }
}
