package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.responses.MemberResponse;

import java.util.List;
import java.util.UUID;

public interface MemberService {
    List<MemberResponse> getMembersByClubId(UUID clubId);

    void joinClub(UUID userId, UUID clubId);

    void cancelJoinClub(UUID userId, UUID clubId);

    void updateMemberRole(UUID memberId, UUID newRoleId);

    void acceptMember(UUID memberId);

    void rejectMember(UUID memberId);
}
