package com.project.fcm.event_service.dtos.responses;

import lombok.Data;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class EventResponse {
    private UUID id;
    private String name;
    private String introduction;
    private String content;

    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private String status;
    private UUID createdBy;

    private Double budget;
    private String planUrl;

    private List<EventImageResponse> images;
    private List<EventLocationResponse> locations;
    private List<EventOrganizerResponse> organizers;
}
