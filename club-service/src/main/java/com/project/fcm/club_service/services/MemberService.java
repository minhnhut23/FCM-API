package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.responses.MemberClubResponse;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.enums.MemberStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberService {
    List<MemberResponse> getMembersByClubId(UUID clubId);

    void joinClub(UUID userId, UUID clubId);

    void cancelJoinClub(UUID userId, UUID clubId);

    void updateMemberRole(UUID memberId, UUID newRoleId);

    void updateMemberStatus(UUID memberId, MemberStatus newStatus);

    boolean hasRole(UUID userId, UUID clubId, String roleName);

    MemberClubResponse getMemberByUserIdAndClubId(UUID userId, UUID clubId);

}
