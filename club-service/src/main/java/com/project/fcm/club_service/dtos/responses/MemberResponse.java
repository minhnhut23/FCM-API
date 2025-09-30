package com.project.fcm.club_service.dtos.responses;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class MemberResponse {
    private UUID id;
    private UUID userId;
    private String status;
    private String roleName;
}
