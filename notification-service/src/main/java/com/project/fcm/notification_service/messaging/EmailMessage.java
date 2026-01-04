package com.project.fcm.notification_service.messaging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailMessage {
    private UUID userId;
    private UUID clubId;
    private String subject;
    private String templateName;
    private Map<String, Object> variables;
}
