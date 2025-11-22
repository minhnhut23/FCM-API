package com.project.fcm.club_service.dtos.responses;

import java.util.List;
import java.util.UUID;

import com.project.fcm.club_service.dtos.requests.MemberUpdateItemRequest;

import lombok.Data;

@Data
public class UpdateMembersResponse {
    private UUID requestId;
    private UUID clubId;
    private UUID senderId;
    private String status; // PENDING, APPROVED, REJECTED
    private List<MemberUpdateItemRequest> items; // danh sách member + role
}
