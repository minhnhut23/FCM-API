package com.project.fcm.identity_service.dtos.responses;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MemberStatisticResponse {
    private UUID clubId;
    private String clubName;
    private boolean activeAtEnd;
    private LocalDate joinDate;
    private LocalDate leaveDate;
}
