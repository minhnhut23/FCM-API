package com.project.fcm.club_service.configs;

import com.project.fcm.club_service.clients.UserClientNoAuth;
import com.project.fcm.club_service.dtos.responses.UserResponse;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubFund;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.repositories.ClubFundRepository;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.seed.ClubData;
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
                               ConversationSender conversationSender) {
        return args -> {
            List<String> defaultRoles = List.of(
                    "president", "vice_President", "treasurer", "member");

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

                    clubRepository.save(club);
                    ClubFund fund = new ClubFund();
                    fund.setClub(club);
                    clubFundRepository.save(fund);

                    System.out.println("Create Club Successfully!");

                    req.getMembers().forEach(m -> {
                        UserResponse user = userClient.getUserByEmail(m.getEmail());
                        ClubRole role = roleRepository.findByNameIgnoreCase(m.getRole()).orElseThrow(() -> new RuntimeException("Role not found"));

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
                            System.out.println("Add user " + user.getName() + " to club " + club.getName() + " successfully!");
                        }
                    });

                    List<UUID> userIds = memberRepository.findByClub(club)
                            .stream()
                            .map(Member::getUserId)
                            .collect(Collectors.toList());

                    conversationSender.sendCreateConversationRequest(
                            club.getName(),
                            club.getAvatarURL(),
                            "CLUB",
                            userIds
                    );

                }
            });

            System.out.println("✔ Sample clubs initialized.");
        };
    }
}
