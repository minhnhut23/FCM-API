package com.project.fcm.club_service.dtos.responses;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MemberStatistic {
    private UUID clubId;
    private String clubName;
    private boolean activeAtEnd;
    private LocalDate joinDate;
    private LocalDate leaveDate;
}
