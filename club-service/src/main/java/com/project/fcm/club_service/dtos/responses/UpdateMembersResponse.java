package com.project.fcm.club_service.dtos.responses;

import com.project.fcm.club_service.models.enums.MemberRequestStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class UpdateMembersResponse {

    private UUID requestId;

    private UUID clubId;

    private UUID senderId;

    private MemberRequestStatus status;

    private String rejectReason;

    private String signatureUrl;

    private LocalDateTime createdAt;

    private List<UpdateMembersItemResponse> members;
}
