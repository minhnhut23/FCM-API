package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.GoogleUser;

public interface GoogleVerifierService {
    GoogleUser verify(String idToken);
}
