package com.project.fcm.form_service.dtos.responses;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;

@Data
public class EventClientRespone {
    private UUID id;
    private UUID clubId;
    private LocalDateTime endAt;
    private String title;
}
