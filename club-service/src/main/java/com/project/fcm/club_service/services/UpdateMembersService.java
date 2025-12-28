package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.UpdateMembersItemRequest;
import com.project.fcm.club_service.dtos.requests.UpdateMembersRequestDTO;
import com.project.fcm.club_service.dtos.responses.UpdateMembersResponse;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface UpdateMembersService {

    UpdateMembersResponse send(UpdateMembersRequestDTO request);

    UpdateMembersResponse cancel(UUID requestId);

    UpdateMembersResponse process(UUID requestId, boolean approve);

    List<UpdateMembersItemRequest> update(UUID requestId, UpdateMembersRequestDTO request);

    Page<UpdateMembersResponse> getAll(MemberRequestStatus status, Pageable pageable);

    UpdateMembersResponse getDetail(UUID requestId);
}
