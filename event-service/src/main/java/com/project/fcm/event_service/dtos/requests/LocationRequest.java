package com.project.fcm.event_service.dtos.requests;

import lombok.Data;

@Data
public class LocationRequest {
    private String name;
    private String area;
    private Integer capacity;
}
