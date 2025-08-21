package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.DeleteClubRequest;
import com.project.fcm.club_service.dtos.responses.DeleteClubResponse;

import java.util.List;
import java.util.UUID;

public interface DeleteClubFormService {
    DeleteClubResponse createDeleteRequest(UUID requesterId, DeleteClubRequest request);

    List<DeleteClubResponse> getAllRequests();

    DeleteClubResponse approveRequest(UUID requestId);

    DeleteClubResponse rejectRequest(UUID requestId, String reason);
}
