package com.project.fcm.identity_service.configs;

import com.project.fcm.identity_service.models.Role;
import com.project.fcm.identity_service.models.User;
import com.project.fcm.identity_service.repositories.RoleRepository;
import com.project.fcm.identity_service.repositories.UserRepository;
import com.project.fcm.identity_service.seed.UserData;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@AllArgsConstructor
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(RoleRepository roleRepository, UserRepository userRepository) {
        return args -> {
            List<String> defaultRoles = List.of(
                    "admin", "student"
            );

            for (String roleName : defaultRoles) {
                roleRepository.findByName(roleName)
                        .orElseGet(() -> {
                            return roleRepository.save(new Role(roleName));
                        });
            }

            UserData.sampleUsers().forEach(req -> {

                if (userRepository.existsByEmail(req.getEmail())) {
                    System.out.println("User with email: " + req.getEmail() + " already exists, skipping.");
                } else {
                    User user = new User();
                    user.setName(req.getName());
                    user.setEmail(req.getEmail());
                    user.setCode(req.getCode());
                    user.setMajor(req.getMajor());
                    user.setGender(req.getGender());
                    user.setBirthday(req.getBirthday());
                    user.setAvatarURL(req.getAvatar());

                    String roleName = req.getRole() != null ? req.getRole() : "student";

                    Role role = roleRepository.findByName(roleName)
                            .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));
                    user.setRole(role);

                    userRepository.save(user);
                }
            });

            System.out.println("✔ Sample users initialized.");
        };
    }
}
