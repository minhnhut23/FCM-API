package com.project.fcm.identify_service.services;

import com.project.fcm.identify_service.dtos.GoogleUser;
import com.project.fcm.identify_service.models.User;

public interface UserService {
    User findUserByEmail(String email);
}
