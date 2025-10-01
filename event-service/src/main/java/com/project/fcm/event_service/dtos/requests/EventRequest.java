package com.project.fcm.event_service.dtos.requests;

import com.project.fcm.event_service.models.enums.EventStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class EventRequest {
    private String name;
    private String introduction;
    private String content;
    private String location;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private EventStatus status;
    private UUID clubId;

    /** Danh sách ảnh */
    private List<EventImageRequest> images;
}
