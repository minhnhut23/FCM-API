package com.project.fcm.club_service.dtos.responses;

import java.util.UUID;

import com.project.fcm.club_service.models.enums.RequestClubStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdateClubResponse {

    private UUID requestId;
    private UUID clubId;
    private RequestClubStatus status;

    // ===== CURRENT CLUB =====
    private String currentName;
    private String currentIntroduction;
    private String currentRule;
    private String currentAvatarUrl;
    private String currentBackgroundUrl;

    // ===== PROPOSED UPDATE =====
    private String newName;
    private String newIntroduction;
    private String newRule;
    private String newAvatarUrl;
    private String newBackgroundUrl;

    private String signatureUrl;
    private String rejectReason;
}
