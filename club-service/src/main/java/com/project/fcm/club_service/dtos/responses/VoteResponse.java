package com.project.fcm.club_service.dtos.responses;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class VoteResponse {
    private UUID id;
    private String name;
    private boolean isActive;
    private List<VoteResultResponse> results;
}
