package com.project.fcm.club_service.dtos.responses;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class CreateClubResponse {
    private UUID id;
    private String name;
    private String introduction;
    private String status;
    private UUID founderId;
    private List<String> fileUrls;
}
