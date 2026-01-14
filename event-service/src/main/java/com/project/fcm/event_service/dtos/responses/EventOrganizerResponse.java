package com.project.fcm.event_service.dtos.responses;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventOrganizerResponse {
    private UUID id;
    private UUID eventId;
    private UUID clubId;
    private String organizerType;
    private String status;
}
