package com.project.fcm.notification_service.services.impls;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.project.fcm.notification_service.dtos.GoogleUser;
import com.project.fcm.notification_service.services.AuthenticationService;
import com.project.fcm.notification_service.services.UserService;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@AllArgsConstructor
@RequiredArgsConstructor
public class AuthenticationServiceImplement implements AuthenticationService {

    @Value("${google.client.id}")
    private String CLIENT_ID;
    private GoogleIdTokenVerifier verifier;

    @PostConstruct
    public void init() throws Exception {
        verifier = new GoogleIdTokenVerifier.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JacksonFactory.getDefaultInstance()
        )
                .setAudience(Collections.singletonList(CLIENT_ID))
                .build();
    }

    @Override
    public GoogleUser verify(String idTokenString) {
        try {
            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken != null) {
                GoogleIdToken.Payload payload = idToken.getPayload();
                return new GoogleUser(
                        payload.getEmail()
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
