package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.UpdateMembersRequestDTO;
import com.project.fcm.club_service.dtos.responses.UpdateMembersResponse;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface UpdateMembersService {
        Page<UpdateMembersResponse> getAll(
                        MemberRequestStatus status,
                        Pageable pageable);

        Page<UpdateMembersResponse> getByClub(
                        UUID clubId,
                        MemberRequestStatus status,
                        Pageable pageable);

        UpdateMembersResponse getById(UUID requestId);

        UpdateMembersResponse createRequest(
                        UUID clubId,
                        UpdateMembersRequestDTO form,
                        MultipartFile signatureFile);

        UpdateMembersResponse updateRequest(UUID requestId, UpdateMembersRequestDTO form);

        UpdateMembersResponse approve(UUID requestId);

        UpdateMembersResponse reject(UUID requestId, String reason);

        UpdateMembersResponse cancel(UUID requestId);
}
