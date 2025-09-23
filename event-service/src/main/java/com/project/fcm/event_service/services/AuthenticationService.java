package com.project.fcm.event_service.services;

import com.project.fcm.event_service.dtos.GoogleUser;

public interface AuthenticationService {
    GoogleUser verify(String idToken);
}
