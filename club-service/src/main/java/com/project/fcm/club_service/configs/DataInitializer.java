package com.project.fcm.club_service.configs;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.User;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.repositories.UserRepository;
import com.project.fcm.club_service.seed.ClubData;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.project.fcm.club_service.models.enums.ClubStatus.ACTIVE;

@AllArgsConstructor
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(ClubRoleRepository roleRepository, ClubRepository clubRepository, UserRepository userRepository, MemberRepository memberRepository) {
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

//            ClubData.sampleClubs().forEach(req -> {
//                if (clubRepository.existsByNameIgnoreCase(req.getName())) {
//                    System.out.println("Club: " + req.getName() + " already exists, skipping.");
//                } else {
//                    Club club = new Club();
//                    club.setName(req.getName());
//                    club.setIntroduction(req.getIntroduction());
//                    club.setStatus(ClubStatus.ACTIVE);
//
//                    clubRepository.save(club);
//
//                    System.out.println("Create Club Successfully!");
//
//                    req.getMembers().forEach(m -> {
//                        User user = userRepository.findByEmail(m.getEmail()).orElseThrow(() -> new RuntimeException("User not found"));
//                        ClubRole role = roleRepository.findByNameIgnoreCase(m.getRole()).orElseThrow(() -> new RuntimeException("Role not found"));
//
//                        if (memberRepository.existsByUserAndClub(user, club)) {
//                            System.out.println("User " + user.getName() + " already exist in club: " + club.getName());
//                        } else {
//                            Member member = new Member();
//                            member.setClub(club);
//                            member.setUser(user);
//                            member.setClubRole(role);
//                            member.setStatus(MemberStatus.ACTIVE);
//
//                            memberRepository.save(member);
//                            System.out.println("Add user " + user.getName() + " to club " + club.getName() + " successfully!");
//                        }
//                    });
//                }
//            });
//
//            System.out.println("✔ Sample clubs initialized.");
        };
    }
}
