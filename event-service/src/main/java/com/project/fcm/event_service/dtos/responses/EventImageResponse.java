package com.project.fcm.event_service.dtos.responses;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class EventImageResponse {
    private UUID id;
    private String imageUrl;
}
