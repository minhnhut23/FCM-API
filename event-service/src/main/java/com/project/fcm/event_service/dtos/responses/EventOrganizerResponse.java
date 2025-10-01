package com.project.fcm.event_service.dtos.responses;

import com.project.fcm.event_service.models.enums.OrganizerStatus;
import com.project.fcm.event_service.models.enums.OrganizerType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class EventOrganizerResponse {
    private UUID id;
    private UUID eventId;
    private UUID clubId;
    private OrganizerType organizerType;
    private OrganizerStatus status;
    private LocalDateTime joinedAt;
}
