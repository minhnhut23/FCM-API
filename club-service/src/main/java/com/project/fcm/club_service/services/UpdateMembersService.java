package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.MemberUpdateItemRequest;
import com.project.fcm.club_service.dtos.requests.UpdateMembersRequest;
import com.project.fcm.club_service.dtos.responses.MemberUpdateItemResponse;
import com.project.fcm.club_service.models.UpdateMembersRecord;
import com.project.fcm.club_service.models.enums.RequestStatus;

import java.util.List;
import java.util.UUID;

public interface UpdateMembersService {

    List<MemberUpdateItemRequest> sendUpdateMembersRequest(UUID clubId, UpdateMembersRequest request);

    List<MemberUpdateItemResponse> approveUpdateMembersRequest(UUID requestId);

    String rejectUpdateMembersRequest(UUID requestId);

    List<UpdateMembersRecord> getRequestsByClub(UUID clubId, RequestStatus status);

    List<UpdateMembersRecord> getRequestsBySender(UUID senderId);
}