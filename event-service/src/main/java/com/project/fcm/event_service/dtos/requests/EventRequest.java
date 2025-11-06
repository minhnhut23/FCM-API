package com.project.fcm.event_service.dtos.requests;

import com.project.fcm.event_service.models.enums.EventStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Data
public class EventRequest {
    private String name;
    private String introduction;
    private String content;
    private String location;

    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private EventStatus status;

    private UUID clubId;

    private List<EventImageRequest> images;
}
