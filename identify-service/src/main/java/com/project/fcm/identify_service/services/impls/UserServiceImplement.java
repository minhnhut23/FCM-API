package com.project.fcm.identify_service.services.impls;

import com.project.fcm.identify_service.dtos.GoogleUser;
import com.project.fcm.identify_service.models.Role;
import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.repositories.RoleRepository;
import com.project.fcm.identify_service.repositories.UserRepository;
import com.project.fcm.identify_service.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImplement implements UserService {

    private final UserRepository userRepository;

    @Override
    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid Account"));
    }
}
