package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.LeaveClubFormRequest;
import com.project.fcm.club_service.dtos.responses.LeaveClubFormResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface LeaveClubService {

    LeaveClubFormResponse createRequestLeave(LeaveClubFormRequest request);

    Page<LeaveClubFormResponse> getAllRequestsByClubId(UUID clubId, Pageable pageable);

    LeaveClubFormResponse getRequestById(UUID requestId);

    void cancelRequest(UUID requestId);

    LeaveClubFormResponse processRequest(UUID requestId, boolean approved, UUID processedById);

    boolean hasPendingRequest(UUID memberId, UUID clubId);
}
