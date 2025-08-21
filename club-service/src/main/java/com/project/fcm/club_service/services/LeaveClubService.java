package com.project.fcm.club_service.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.project.fcm.club_service.dtos.requests.LeaveClubFormRequest;
import com.project.fcm.club_service.dtos.responses.LeaveClubFormResponse;

public interface LeaveClubService {
    LeaveClubFormResponse createRequestLeave(UUID clubId, LeaveClubFormRequest request, UUID currentUserId);

    Page<LeaveClubFormResponse> getAllRequestsByClubId(UUID clubId, Pageable pageable);

    LeaveClubFormResponse getRequestById(UUID requestId);

    void cancelRequest(UUID requestId);

    LeaveClubFormResponse processRequest(UUID requestId, boolean approved, UUID updatedById);
}
