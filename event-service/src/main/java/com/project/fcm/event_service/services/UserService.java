package com.project.fcm.event_service.services;

import com.project.fcm.event_service.models.User;

public interface UserService {
    User findUserByEmail(String email);
}
