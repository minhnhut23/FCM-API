package com.project.fcm.event_service.dtos.responses;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Builder
@Data
public class LocationResponse {
    private UUID id;
    private String name;
    private String area;
    private Integer capacity;
}
