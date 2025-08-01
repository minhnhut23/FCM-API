package com.project.fcm.club_service.dtos.requests;

import java.util.UUID;

import lombok.Data;

@Data
public class LeaveClubFormRequest {
    private UUID studentClubId;
    private String reason;
}
