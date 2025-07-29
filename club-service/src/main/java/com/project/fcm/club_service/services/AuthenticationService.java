package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.GoogleUser;

public interface AuthenticationService {
    GoogleUser verify(String idToken);
}
