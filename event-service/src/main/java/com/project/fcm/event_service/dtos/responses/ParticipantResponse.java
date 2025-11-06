package com.project.fcm.event_service.dtos.responses;

import com.project.fcm.event_service.models.enums.ParticipantStatus;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Builder
@Data
public class ParticipantResponse {
    private UUID id;
    private UUID userId;
    private ParticipantStatus status;
}
