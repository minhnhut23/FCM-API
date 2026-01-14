package com.project.fcm.identity_service.dtos.responses;

import java.time.LocalDate;
import java.util.UUID;

import com.project.fcm.identity_service.models.enums.EventType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EventStatisticItem {
    private UUID eventId;
    private String eventName;
    private EventType eventType;
    private LocalDate eventDate;
    private boolean attended;
}
