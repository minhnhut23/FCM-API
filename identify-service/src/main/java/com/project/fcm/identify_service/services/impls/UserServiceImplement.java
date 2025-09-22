package com.project.fcm.identify_service.services.impls;

import com.project.fcm.identify_service.dtos.requests.UpdateUserRequest;
import com.project.fcm.identify_service.dtos.responses.UserResponse;
import com.project.fcm.identify_service.messaging.NotificationSender;
import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.repositories.UserRepository;
import com.project.fcm.identify_service.services.UserService;
import com.project.fcm.identify_service.utils.mappers.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class UserServiceImplement implements UserService {

    private final UserRepository userRepository;
    private final NotificationSender notificationSender;

    @Override
    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not Found!"));
    }

    @Override
    public UserResponse findUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not Found!"));
        return UserMapper.toUser(user);
    }

    @Override
    public UserResponse updateCurrentUser(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserMapper.updateFromRequest(user, request);

        userRepository.save(user);

        return UserMapper.toUser(user);
    }

    @Override
    public Page<UserResponse> searchUsers(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<User> users = userRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword, keyword, keyword, pageable);

        List<UserResponse> responseList = users.getContent()
                .stream()
                .filter(Objects::nonNull)
                .map(UserMapper::toUser)
                .toList();
        return new PageImpl<>(responseList, pageable, users.getTotalElements());


    }

    @Override
    public Page<UserResponse> findAllUsers(int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<User> users = userRepository.findAll(pageable);

        List<UserResponse> responseList = users.getContent()
                .stream()
                .filter(Objects::nonNull)
                .map(UserMapper::toUser)
                .toList();
        return new PageImpl<>(responseList, pageable, users.getTotalElements());
    }

    @Override
    public UserResponse updateStudentUser(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!Objects.equals(user.getRole().getName(), "student")) throw new RuntimeException("You cannot edit this user");

        UserMapper.updateFromRequest(user, request);

        userRepository.save(user);

        notificationSender.sendNotification(
                user.getId(),
                "Your information has been updated!",
                ""
        );

        return UserMapper.toUser(user);
    }
}
