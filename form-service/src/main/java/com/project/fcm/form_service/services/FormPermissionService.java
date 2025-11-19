package com.project.fcm.form_service.services;

import com.project.fcm.form_service.clients.ClubClient;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class FormPermissionService {

    private final ClubClient clubClient;

    public FormPermissionService(ClubClient clubClient) {
        this.clubClient = clubClient;
    }

    public boolean canCreateForm(UUID userId, UUID clubId, String localRole) {
        if ("ADMIN".equalsIgnoreCase(localRole))
            return true;

        String clubRole = clubClient.getUserRoleInClub(clubId, userId);
        return "PRESIDENT".equalsIgnoreCase(clubRole) || "VICE".equalsIgnoreCase(clubRole);
    }
}
