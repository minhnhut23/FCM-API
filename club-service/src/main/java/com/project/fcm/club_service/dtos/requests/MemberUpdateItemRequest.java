package com.project.fcm.club_service.dtos.requests;

import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MemberUpdateItemRequest {
    private UUID memberId;
    private UUID roleId;
}