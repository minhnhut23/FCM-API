package com.project.fcm.event_service.dtos.requests;

import lombok.Data;

@Data
public class RejectEventRequest {
    private String reason;
}
