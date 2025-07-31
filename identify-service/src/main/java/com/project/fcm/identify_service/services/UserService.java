package com.project.fcm.identify_service.services;

import com.project.fcm.identify_service.dtos.requests.CreateUserRequest;
import com.project.fcm.identify_service.dtos.requests.UpdateUserRequest;
import com.project.fcm.identify_service.dtos.responses.UserResponse;
import com.project.fcm.identify_service.models.User;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface UserService {
    User findUserByEmail(String email);

    User findUserById(UUID userId);

    UserResponse updateCurrentUser(UUID userId, UpdateUserRequest request);

    Page<UserResponse> searchUsers(String keyword, int page, int size);

    Page<UserResponse> findAllUsers(int page, int size);

    void addUser(CreateUserRequest request);

    UserResponse updateStudentUser(UUID userId, UpdateUserRequest request);
}
