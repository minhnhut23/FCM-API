package com.project.fcm.club_service.dtos.responses;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class MemberFundStatusResponse {
    private UUID id;
    private UUID clubId;
    private UUID userId;
    private String userName;
    private String code;
    private String amount;
    private Boolean isRequested;
    private Boolean isConfirm;
    private LocalDateTime confirmDate;
}
