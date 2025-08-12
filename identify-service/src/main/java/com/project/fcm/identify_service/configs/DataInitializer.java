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
import java.util.UUID;

@AllArgsConstructor
@Configuration
public class DataInitializer {

    private final UserService userService;

    @Bean
    CommandLineRunner initData(RoleRepository roleRepository,  UserRepository userRepository) {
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

            if (userRepository.count() == 0) {
                UserData.sampleUsers().forEach(req -> {
                    User user = new User();
                    user.setName(req.getName());
                    user.setEmail(req.getEmail());
                    user.setCode(req.getCode());
                    user.setMajor(req.getMajor());
                    user.setGender(req.getGender());
                    user.setBirthday(req.getBirthday());

                    String roleRequest = req.getRole();

                    Role role;
                    if (roleRequest != null) {
                        role = roleRepository.findByName(req.getRole())
                                .orElseThrow(() -> new RuntimeException("Role not found: " + req.getRole()));
                    } else {
                        role = roleRepository.findByName("student")
                                .orElseThrow(() -> new RuntimeException("Role not found: " + req.getRole()));
                    }
                    user.setRole(role);

                    userRepository.save(user);
                });
            }

            System.out.println("✔ Sample users initialized.");
        };
    }
}
