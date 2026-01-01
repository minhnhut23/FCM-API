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

    private String eventType;

    private Double budget;
    private String plan;
    private String location;
    private String signatureUrl;

    private List<String> images;
    private List<EventOrganizerResponse> organizers;

    private String rejectReason;
}
