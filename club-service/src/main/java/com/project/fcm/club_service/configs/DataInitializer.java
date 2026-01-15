package com.project.fcm.club_service.configs;

import com.project.fcm.club_service.clients.UserClientNoAuth;
import com.project.fcm.club_service.dtos.responses.MoneyParseResponse;
import com.project.fcm.club_service.dtos.responses.UserResponse;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.models.*;
import com.project.fcm.club_service.models.enums.*;
import com.project.fcm.club_service.repositories.*;
import com.project.fcm.club_service.seed.ClubData;
import com.project.fcm.club_service.services.FundService;
import com.project.fcm.club_service.utils.FundUtil;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@AllArgsConstructor
@Configuration
public class DataInitializer {

    private final UserClientNoAuth userClient;

    @Bean
    CommandLineRunner initData(
            ClubRoleRepository roleRepository,
            ClubRepository clubRepository,
            MemberRepository memberRepository,
            ClubFundRepository clubFundRepository,
            ConversationSender conversationSender,
            FundTransactionRepository transactionRepository,
            FundService fundService,
            VoteQuestionRepository voteQuestionRepository,
            VoteOptionRepository optionRepository,
            CreateClubRepository createClubRepository) {

        return args -> init(roleRepository, clubRepository, memberRepository,
                clubFundRepository, conversationSender,
                transactionRepository, fundService,
                voteQuestionRepository, optionRepository, createClubRepository);
    }

    @Transactional
    void init(
            ClubRoleRepository roleRepository,
            ClubRepository clubRepository,
            MemberRepository memberRepository,
            ClubFundRepository clubFundRepository,
            ConversationSender conversationSender,
            FundTransactionRepository transactionRepository,
            FundService fundService,
            VoteQuestionRepository voteQuestionRepository,
            VoteOptionRepository optionRepository,
            CreateClubRepository createClubRepository) {

        /*
         * =======================
         * 1. INIT ROLE TEMPLATE
         * =======================
         */
        Map<Integer, String> defaultRoles = Map.of(
                0, "PRESIDENT",
                1, "VICE PRESIDENT",
                2, "TREASURER",
                4, "MEMBER");

        for (Map.Entry<Integer, String> entry : defaultRoles.entrySet()) {
            int priority = entry.getKey();
            String roleName = entry.getValue();

            boolean exists = roleRepository
                    .findFirstByPriorityAndClubIsNull(priority)
                    .isPresent();

            if (!exists) {
                ClubRole role = ClubRole.builder()
                        .priority(priority)
                        .name(roleName)
                        .club(null)
                        .build();

                roleRepository.save(role);
            }
        }

        /*
         * =======================
         * 2. INIT CLUBS
         * =======================
         */
        ClubData.sampleClubs().forEach(req -> {

            if (clubRepository.existsByNameIgnoreCase(req.getName())) {
                System.out.println("Club already exists: " + req.getName());
                return;
            }

            CreateClubForm form = new CreateClubForm();
            form.setName(req.getName());
            form.setRule(req.getRule());
            form.setIntroduction(req.getIntroduction());
            form.setAvatarURL(req.getAvatarUrl());
            form.setStatus(RequestClubStatus.APPROVED);

            Club club = new Club();
            club.setName(req.getName());
            club.setIntroduction(req.getIntroduction());
            club.setStatus(ClubStatus.ACTIVE);
            club.setAvatarUrl(req.getAvatarUrl());
            club.setBackgroundUrl(req.getBackgroundUrl());
            clubRepository.save(club);

            form.setClub(club);

            ClubFund fund = new ClubFund();
            fund.setClub(club);
            clubFundRepository.save(fund);

            /*
             * =======================
             * 3. CLONE ROLES TO CLUB
             * =======================
             */
            List<ClubRole> clubRoles = roleRepository.findByClubIsNull()
                    .stream()
                    .map(r -> ClubRole.builder()
                            .club(club)
                            .priority(r.getPriority())
                            .name(r.getName())
                            .build())
                    .toList();

            roleRepository.saveAll(clubRoles);

            /*
             * =======================
             * 4. INIT MEMBERS
             * =======================
             */
            req.getMembers().forEach(m -> {
                try {
                    UserResponse user = userClient.getUserByEmail(m.getEmail());

                    if (memberRepository.existsByUserIdAndClubId(user.getId(), club.getId())) {
                        System.out.println("User already in club: " + user.getName());
                        return;
                    }

                    if (m.getPriority() <= 2 &&
                            memberRepository.existsByClubAndClubRole_Priority(club, m.getPriority())) {
                        System.err.println(
                                "Skip " + user.getName() +
                                        " - priority " + m.getPriority() +
                                        " already taken in club " + club.getName());
                        return;
                    }

                    ClubRole role = roleRepository
                            .findByClubAndPriority(club, m.getPriority())
                            .orElse(null);

                    if (role == null) {
                        System.err.println("Role not found for priority " + m.getPriority());
                        return;
                    }

                    if (role.getPriority() == 0) {
                        form.setFounderId(user.getId());
                        createClubRepository.save(form);
                    }

                    Member member = new Member();
                    member.setClub(club);
                    member.setUserId(user.getId());
                    member.setClubRole(role);
                    member.setName(user.getName());
                    member.setCode(user.getCode());
                    member.setStatus(MemberStatus.ACTIVE);
                    member.setJoinedDate(LocalDateTime.now());
                    memberRepository.save(member);

                } catch (Exception e) {
                    System.err.println("Add member failed: " + e.getMessage());
                }
            });

            /*
             * =======================
             * 5. CREATE CONVERSATION
             * =======================
             */
            try {
                List<UUID> userIds = memberRepository.findByClub(club)
                        .stream()
                        .map(Member::getUserId)
                        .collect(Collectors.toList());

                conversationSender.sendCreateConversationRequest(
                        club.getName(),
                        club.getAvatarUrl(),
                        userIds);
            } catch (Exception e) {
                System.err.println("Conversation creation failed for club " + club.getName());
            }

            /*
             * =======================
             * 6. INIT FUND TRANSACTIONS
             * =======================
             */
            req.getTransactions().forEach(f -> {
                if (transactionRepository.existsByContentAndFund_Club(f.getContent(), club)) {
                    return;
                }

                MoneyParseResponse money = FundUtil.parseMoneyInput(f.getMoneyInput());

                FundTransaction transaction = new FundTransaction();
                transaction.setFund(fund);
                transaction.setContent(f.getContent());
                transaction.setType(
                        "-".equals(money.getSign())
                                ? TransactionType.EXPENSE
                                : TransactionType.INCOME);
                transaction.setAmount(money.getAmount());

                transaction = transactionRepository.save(transaction);
                fundService.saveAudit(null, transaction, AuditAction.CREATE);
            });

            /*
             * =======================
             * 7. INIT VOTES
             * =======================
             */
            if (req.getVotes() == null || req.getVotes().isEmpty()) {
                return;
            }

            // 1. Load toàn bộ member của club 1 lần
            Map<String, UUID> memberMap = memberRepository.findByClub(club).stream()
                    .filter(m -> m.getName() != null)
                    .collect(Collectors.toMap(
                            m -> m.getName().trim().toLowerCase(),
                            Member::getUserId,
                            (a, b) -> a));

            req.getVotes().forEach(v -> {
                // 2. Validate question
                if (v.getName() == null || v.getName().isBlank()
                        || v.getOptions() == null
                        || v.getOptions().size() < 2) {
                    return;
                }

                // 3. Create question
                VoteQuestion question = new VoteQuestion();
                question.setName(v.getName().trim());
                question.setClub(club);
                question.setIsActive(Boolean.TRUE.equals(v.getIsActive()));
                voteQuestionRepository.save(question);

                // 4. Check duplicate option name
                Set<String> uniqueOptionNames = new HashSet<>();

                List<VoteOption> options = v.getOptions().stream()
                        .filter(o -> o.getName() != null && !o.getName().isBlank())
                        .filter(o -> uniqueOptionNames.add(o.getName().trim().toLowerCase()))
                        .map(o -> {
                            // 5. Create option
                            VoteOption option = new VoteOption();
                            option.setName(o.getName().trim());
                            option.setQuestion(question);

                            // 6. Handle votes
                            if (o.getAnswers() != null && !o.getAnswers().isEmpty()) {
                                List<Vote> votes = o.getAnswers().stream()
                                        .map(a -> {
                                            if (a.getUserName() == null)
                                                return null;

                                            UUID userId = memberMap.get(
                                                    a.getUserName().trim().toLowerCase());
                                            if (userId == null)
                                                return null;

                                            Vote vote = new Vote();
                                            vote.setOption(option);
                                            vote.setVotedBy(userId);
                                            return vote;
                                        })
                                        .filter(Objects::nonNull)
                                        .toList();

                                option.setVote(votes);
                            }

                            return option;
                        })
                        .toList();

                // 7. Save options + votes (cascade hoặc saveAll)
                optionRepository.saveAll(options);
            });

        });

        System.out.println("✔ Sample clubs initialized safely.");
    }
}
