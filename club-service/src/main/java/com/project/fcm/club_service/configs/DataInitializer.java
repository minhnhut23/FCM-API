package com.project.fcm.club_service.configs;

import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@AllArgsConstructor
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(ClubRoleRepository roleRepository) {
        return args -> {
            List<String> defaultRoles = List.of(
                    "president", "vice_President", "treasurer", "member"            );

            for (String roleName : defaultRoles) {
                roleRepository.findByNameIgnoreCase(roleName)
                        .orElseGet(() -> {
                            return roleRepository.save(new ClubRole(roleName));
                        });
            }
        };
    }
}
