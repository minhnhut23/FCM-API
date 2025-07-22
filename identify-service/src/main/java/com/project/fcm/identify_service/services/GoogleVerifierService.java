package com.project.fcm.identify_service.services;

import com.project.fcm.identify_service.dtos.GoogleUser;

public interface GoogleVerifierService {
    GoogleUser verify(String idToken);

}
