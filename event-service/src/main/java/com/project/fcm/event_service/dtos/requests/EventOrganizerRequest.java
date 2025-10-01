package com.project.fcm.event_service.dtos.requests;

import com.project.fcm.event_service.models.enums.OrganizerType;
import lombok.Data;

import java.util.UUID;

@Data
public class EventOrganizerRequest {
    private UUID clubId;
    private OrganizerType organizerType;
}
