package com.project.fcm.club_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClubRoleResponse {
    private UUID id;
    private String name;
    private Integer priority;
    private UUID clubId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
