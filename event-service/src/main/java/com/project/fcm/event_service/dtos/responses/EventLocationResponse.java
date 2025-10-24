package com.project.fcm.event_service.dtos.responses;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class EventLocationResponse {
    private UUID id;
    private LocationResponse location;
    private String note;

    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
}
