package com.project.fcm.identify_service.services;

import com.project.fcm.identify_service.models.User;

import java.util.UUID;

public interface UserService {
    User findUserByEmail(String email);

    User findUserById(UUID userId);

}
