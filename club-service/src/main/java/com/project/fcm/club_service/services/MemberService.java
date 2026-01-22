package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.MemberDraft;
import com.project.fcm.club_service.dtos.requests.MemberRequestDTO;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.MemberStatistic;
import com.project.fcm.club_service.dtos.responses.MemberRequestResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;
import com.project.fcm.club_service.models.enums.MemberRequestType;
import com.project.fcm.club_service.models.enums.MemberStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MemberService {

    Page<MemberResponse> getMembersByClubId(UUID clubId, MemberStatus status, String search, Pageable pageable);

    List<MemberResponse> getManagerMembers(UUID clubId);

    MemberResponse getMemberById(UUID clubId, UUID memberId);

    String getJoinStatus(UUID userId, UUID clubId);

    List<UUID> getManagedClub(UUID userId);

    List<UUID> getClubIdsUserJoined(UUID userId);

    List<MemberStatistic> getMemberStatistics(UUID userId, LocalDate startDate, LocalDate endDate);

    List<UUID> getPresidentClubIds();

    boolean isPresidentOfClub(UUID userId, UUID clubId);

    boolean isManagerOfClub(UUID userId, UUID clubId);

    List<UUID> createMembersFromDraft(List<MemberDraft> memberRequests, Club club);

    Page<MemberRequestResponse> getAllMemberRequests(
            UUID clubId,
            MemberRequestType type,
            MemberRequestStatus status,
            Pageable pageable);

    MemberRequestResponse getMemberRequestById(UUID requestId);

    MemberRequestResponse createMemberRequest(MemberRequestDTO requestDTO);

    void cancelMemberRequest(UUID clubId);

    MemberRequestResponse processMemberRequest(UUID requestId, boolean approved);

    MemberRequestResponse kickMember(UUID memberId, String reason);

    List<UUID> getMembersUserIdByClubId(UUID clubId);
}
