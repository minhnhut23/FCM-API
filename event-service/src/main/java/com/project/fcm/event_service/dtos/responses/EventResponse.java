package com.project.fcm.event_service.dtos.responses;

import com.project.fcm.event_service.models.enums.EventStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class EventResponse {
    private UUID id;
    private String name;
    private String introduction;
    private String content;
    private String location;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private EventStatus status;
    private UUID clubId;
    private List<EventImageResponse> images;
}
