package com.project.fcm.event_service.dtos.requests;

import java.util.UUID;

import lombok.Data;

@Data
public class AttendanceRequest {
    private UUID participantId;
}
