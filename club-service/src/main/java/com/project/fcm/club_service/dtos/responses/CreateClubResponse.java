package com.project.fcm.club_service.dtos.responses;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CreateClubResponse {
    private UUID id;
    private String name;
    private String introduction;
    private String purpose;
    private String rule;
    private String plan;
    private String avatarUrl;
    private String signatureUrl;
    private String status;
    private String reason;
    private UUID founderId;
    private UUID clubId;
    private List<MemberResponse> members;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
