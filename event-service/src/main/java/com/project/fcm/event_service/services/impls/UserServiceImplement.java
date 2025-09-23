package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.models.User;
import com.project.fcm.event_service.repositories.UserRepository;
import com.project.fcm.event_service.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImplement implements UserService {

    private final UserRepository userRepository;

    @Override
    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not Found!"));
    }

}
