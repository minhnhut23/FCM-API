package com.project.fcm.club_service.services;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.project.fcm.club_service.dtos.requests.UpdateClubRequestDTO;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.dtos.responses.UpdateClubResponse;
import com.project.fcm.club_service.models.enums.RequestClubStatus;

public interface UpdateClubService {

    UpdateClubResponse createUpdateRequest(UUID clubId, UpdateClubRequestDTO request);

    UpdateClubResponse getDetail(UUID requestId);

    void cancel(UUID requestId);

    List<UpdateClubResponse> getByClub(UUID clubId);

    void approve(UUID requestId);

    void reject(UUID requestId, String reason);

    Page<UpdateClubResponse> getAll(RequestClubStatus status, Pageable pageable);

}
