package com.project.fcm.identify_service.configs;

import com.project.fcm.identify_service.models.Role;
import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.models.enums.Gender;
import com.project.fcm.identify_service.repositories.RoleRepository;
import com.project.fcm.identify_service.repositories.UserRepository;
import com.project.fcm.identify_service.seed.UserData;
import com.project.fcm.identify_service.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@Configuration
public class DataInitializer {

    private final UserService userService;

    @Bean
    CommandLineRunner initRoles(RoleRepository roleRepository,  UserRepository userRepository) {
        return args -> {
            List<String> defaultRoles = List.of(
                    "admin", "student", "president", "vice president", "accountant", "member"
            );

            for (String roleName : defaultRoles) {
                var check = roleRepository.findByName(roleName)
                        .orElseGet(() -> {
                            return roleRepository.save(new Role(roleName));
                        });
            }

            String adminEmail = "minhnhut23.work@gmail.com";
            if (userRepository.findByEmail(adminEmail).isEmpty()) {
                Role adminRole = roleRepository.findByName("admin")
                        .orElseThrow(() -> new RuntimeException("Admin role not found"));

                User admin = new User();
                admin.setName("Tran Minh Nhut");
                admin.setEmail(adminEmail);
                admin.setRole(adminRole);
                admin.setCode("ADMIN001");
                admin.setMajor("System");
                admin.setGender(Gender.MALE);
                admin.setBirthday(LocalDate.of(2000, 1, 1));
                userRepository.save(admin);
            }

            for (var user : UserData.sampleUsers()) {
                userService.addUser(user);
            }
            System.out.println("✔ Sample users initialized.");
        };
    }
}
