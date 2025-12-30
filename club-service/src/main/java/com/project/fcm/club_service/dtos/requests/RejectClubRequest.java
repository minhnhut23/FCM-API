package com.project.fcm.club_service.dtos.requests;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RejectClubRequest {
    private String reason;
}
