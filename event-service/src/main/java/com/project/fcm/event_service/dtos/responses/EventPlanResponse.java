package com.project.fcm.event_service.dtos.responses;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventPlanResponse {
    private String plan;
    private String reason;
    private Double budget;
    private String fileUrl;
}
