package com.project.fcm.club_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class MemberClubResponse {
    private UUID id;
    private UUID userId;
    private UUID clubId;
    private String status;
    private String roleName;
}
