package com.project.fcm.club_service.services;

import com.project.fcm.club_service.models.User;

import java.util.UUID;

public interface UserService {
    User findUserByEmail(String email);

    User findUserById(UUID userId);
}
