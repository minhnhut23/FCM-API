package com.project.fcm.identity_service.dtos.responses;

import java.util.List;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserStatisticsResponse {
    private UUID userId;
    private String name;
    private String code;
    private List<MemberStatisticResponse> memberStatistics;
    private EventStatisticsResponse eventStatistics;
}
