package com.project.fcm.identity_service.dtos.responses;

import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EventStatisticsResponse {
    private long totalJoined;
    private long totalAttended;
    private Map<String, Integer> joinedByType;
    private Map<String, Integer> attendedByType;
    private List<EventStatisticItem> eventsJoined;
}
