package com.project.fcm.form_service.services;

import com.project.fcm.form_service.clients.ClubClient;
import com.project.fcm.form_service.models.Form;
import com.project.fcm.form_service.utils.SecurityUtil;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class FormPermissionService {

    private final ClubClient clubClient;

    public FormPermissionService(ClubClient clubClient) {
        this.clubClient = clubClient;
    }

    public boolean canCreateForm(UUID userId, UUID clubId) {

        String clubRole = clubClient.getUserRoleInClub(clubId, userId);
        return "PRESIDENT".equalsIgnoreCase(clubRole) || "VICE".equalsIgnoreCase(clubRole);
    }

    public void checkUpdatePermission(Form form) {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));
        String role = SecurityUtil.getCurrentUserRole();

        if (form.getClubId() == null) {
            // Form mặc định → chỉ admin được chỉnh sửa
            if (!"ADMIN".equalsIgnoreCase(role)) {
                throw new RuntimeException("Only admin can edit default forms");
            }
        } else {
            // Form của user/club → chỉ người tạo mới được sửa
            if (!currentUserId.equals(form.getCreatedBy())) {
                throw new RuntimeException("You do not have permission to edit this form");
            }
        }
    }

}
