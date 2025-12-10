package com.project.fcm.event_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ParticipationCheckResponse {
    private boolean joined;
    private boolean checkedIn;
}
