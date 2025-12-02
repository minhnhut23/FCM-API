package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.LeaveClubFormRequest;
import com.project.fcm.club_service.dtos.requests.MemberRequest;
import com.project.fcm.club_service.dtos.requests.MemberUpdateItemRequest;
import com.project.fcm.club_service.dtos.requests.UpdateMembersRequest;
import com.project.fcm.club_service.dtos.responses.CleanupResponse;
import com.project.fcm.club_service.dtos.responses.KickMemberResponse;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.LeaveClubFormResponse;
import com.project.fcm.club_service.dtos.responses.MemberUpdateItemResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.UpdateMembersRecord;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.models.enums.RequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface MemberService {

    // === Members ===
    Page<MemberResponse> getMembersByClubId(UUID clubId, MemberStatus status, String search, Pageable pageable);

    void joinClub(UUID clubId);

    void cancelJoinClub(UUID clubId);

    void updateMemberRole(UUID memberId, UUID newRoleId);

    void updateMemberStatus(UUID memberId, MemberStatus newStatus);

    boolean hasRole(UUID userId, UUID clubId, String roleName);

    MemberResponse getMemberById(UUID clubId, UUID memberId);

    void deleteMember(UUID memberId);

    KickMemberResponse kickMember(UUID memberId, UUID clubId, String reason);

    String getJoinStatus(UUID userId, UUID clubId);

    CleanupResponse cleanUpOutMembers(UUID clubId);

    List<UUID> getClubIdsUserJoined(UUID userId);

    boolean isPresidentOfClub(UUID userId, UUID clubId);

    boolean isPresident(UUID userId);

    List<UUID> createMembersFromDraft(List<MemberRequest> memberRequests, Club club);

    List<UUID> getManagedClub(UUID userId);

    // === Leave Club Requests ===
    LeaveClubFormResponse createLeaveRequest(LeaveClubFormRequest request);

    Page<LeaveClubFormResponse> getAllLeaveRequests(UUID clubId, Pageable pageable);

    LeaveClubFormResponse getLeaveRequestById(UUID requestId);

    void cancelLeaveRequest(UUID requestId);

    LeaveClubFormResponse processLeaveRequest(UUID requestId, boolean approved);

}
