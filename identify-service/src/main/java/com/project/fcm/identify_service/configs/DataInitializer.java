package com.project.fcm.identify_service.configs;

import com.project.fcm.identify_service.models.Role;
import com.project.fcm.identify_service.repositories.RoleRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {
            List<String> defaultRoles = List.of(
                    "admin", "student", "president", "vice president", "accountant", "member"
            );

            for (String roleName : defaultRoles) {
                var check = roleRepository.findByName(roleName)
                        .orElseGet(() -> {
                            System.out.println("Inserting role: " + roleName);
                            return roleRepository.save(new Role(roleName));
                        });

                System.out.println("Check role: " +  check);
            }
        };
    }
}
