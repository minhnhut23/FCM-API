package com.project.fcm.event_service.dtos.requests;

import java.util.List;
import java.util.UUID;

import lombok.Data;

@Data
public class AttendanceListRequest {
    private UUID eventId;
    private List<AttendanceUpdateRequest> participants;
}
