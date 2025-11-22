package com.project.fcm.club_service.dtos.responses;

import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MemberUpdateItemResponse {
    private UUID memberId;
    private UUID oldRoleId;
    private UUID newRoleId;
    private String action; // UPDATE, DOWNGRADE, KEEP
}
