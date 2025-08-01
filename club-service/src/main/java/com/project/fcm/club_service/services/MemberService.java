package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.responses.MemberResponse;

import java.util.List;
import java.util.UUID;

public interface MemberService {
    List<MemberResponse> getMembersByClubId(UUID clubId);

    void registerToClub(UUID userId, UUID clubId);

    void unregisterFromClub(UUID userId, UUID clubId);

    void updateMemberRole(UUID studentClubId, UUID newRoleId);
}
