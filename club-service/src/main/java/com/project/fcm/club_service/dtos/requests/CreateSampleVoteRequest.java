package com.project.fcm.club_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CreateSampleVoteRequest {
    private String name;
    private Boolean isActive;
    private List<SampleVoteOptionRequest> options;
}
