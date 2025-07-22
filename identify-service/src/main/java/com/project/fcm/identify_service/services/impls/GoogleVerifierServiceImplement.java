package com.project.fcm.identify_service.services.impls;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.project.fcm.identify_service.dtos.GoogleUser;
import com.project.fcm.identify_service.services.GoogleVerifierService;
import com.google.api.client.json.jackson2.JacksonFactory;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@AllArgsConstructor
public class GoogleVerifierServiceImplement implements GoogleVerifierService {

    private static final String CLIENT_ID = "637234638772-t2gpntf8chh34gqcdmmrrml2k1qv7rd6.apps.googleusercontent.com";
    private final GoogleIdTokenVerifier verifier;

    public GoogleVerifierServiceImplement() throws Exception {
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
