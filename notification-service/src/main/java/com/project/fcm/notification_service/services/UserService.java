package com.project.fcm.notification_service.services;

import com.project.fcm.notification_service.models.User;

public interface UserService {
    User findUserByEmail(String email);
}
