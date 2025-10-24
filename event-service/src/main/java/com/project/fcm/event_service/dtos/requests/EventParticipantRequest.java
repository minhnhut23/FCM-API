package com.project.fcm.event_service.dtos.requests;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventParticipantRequest {
    private UUID eventId;
    private UUID userId;
}
