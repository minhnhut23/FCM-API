package com.project.fcm.notification_service.services;

import com.project.fcm.notification_service.dtos.GoogleUser;

public interface AuthenticationService {
    GoogleUser verify(String idToken);
}
