package com.project.fcm.club_service.dtos.responses;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KickMemberResponse {
    private String message;
    private MemberResponse member;
    private String reason;
    private UUID kickedById;
}
