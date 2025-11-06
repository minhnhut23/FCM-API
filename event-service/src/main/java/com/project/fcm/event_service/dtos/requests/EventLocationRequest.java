package com.project.fcm.event_service.dtos.requests;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Data
public class EventLocationRequest {
    private UUID locationId;
    private String note;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
}
