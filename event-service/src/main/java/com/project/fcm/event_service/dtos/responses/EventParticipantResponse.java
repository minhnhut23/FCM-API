package com.project.fcm.event_service.dtos.responses;

import com.project.fcm.event_service.models.enums.ParticipantStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventParticipantResponse {
    private UUID id;
    private UUID eventId;
    private UUID userId;
    private ParticipantStatus status;
    private LocalDateTime joinedAt;
    private LocalDateTime attendedAt;
}
