package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.UpdateClubResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.UpdateClubRequest;

public class UpdateClubMapper {
    public static UpdateClubResponse toResponse(UpdateClubRequest req) {

        Club club = req.getClub();

        return UpdateClubResponse.builder()
                .requestId(req.getId())
                .clubId(club.getId())
                .status(req.getStatus())

                // ===== CURRENT CLUB =====
                .currentName(club.getName())
                .currentIntroduction(club.getIntroduction())
                .currentRule(club.getRule())
                .currentAvatarUrl(club.getAvatarUrl())
                .currentBackgroundUrl(club.getBackgroundUrl())

                // ===== PROPOSED UPDATE =====
                .newName(req.getName())
                .newIntroduction(req.getIntroduction())
                .newRule(req.getRule())
                .newAvatarUrl(req.getAvatarUrl())
                .newBackgroundUrl(req.getBackgroundUrl())
                .signatureUrl(req.getSignatureUrl())
                .rejectReason(req.getRejectReason())
                .build();
    }
}
