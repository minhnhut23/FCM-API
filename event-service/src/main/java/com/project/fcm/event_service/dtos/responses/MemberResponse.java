package com.project.fcm.event_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class MemberResponse {
    private UUID id;
    private UUID userId;
    private String name;
    private String code;
    private UUID clubRoleId;
    private String clubRole;
    private String status;
    private LocalDateTime joinedDate;
    private LocalDateTime leftDate;
}
