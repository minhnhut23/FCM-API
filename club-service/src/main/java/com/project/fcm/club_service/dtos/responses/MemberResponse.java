package com.project.fcm.club_service.dtos.responses;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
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
