package com.project.fcm.identify_service.services.impls;

import com.project.fcm.identify_service.dtos.requests.UpdateUserRequest;
import com.project.fcm.identify_service.dtos.responses.UserResponse;
import com.project.fcm.identify_service.models.User;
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
                .orElseThrow(() -> new RuntimeException("User not Found!"));
    }

    @Override
    public User findUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not Found!"));
    }

    @Override
    public UserResponse updateCurrentUser(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getName() != null) user.setName(request.getName());
        if (request.getMajor() != null) user.setMajor(request.getMajor());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getBirthday() != null) user.setBirthday(request.getBirthday());
        if (request.getAddress() != null) user.setAddress(request.getAddress());
        if (request.getNickname() != null) user.setNickname(request.getNickname());
        if (request.getIntroduction() != null) user.setIntroduction(request.getIntroduction());
        if (request.getNationality() != null) user.setNationality(request.getNationality());
        if (request.getEthnicity() != null) user.setEthnicity(request.getEthnicity());
        if (request.getReligion() != null) user.setReligion(request.getReligion());
        if (request.getAvatarURL() != null) user.setAvatarURL(request.getAvatarURL());

        userRepository.save(user);

        return UserResponse.fromUser(user);
    }
}
