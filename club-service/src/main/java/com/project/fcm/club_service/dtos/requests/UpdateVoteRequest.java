package com.project.fcm.club_service.dtos.requests;

import lombok.Data;

import java.util.List;

@Data
public class UpdateVoteRequest {
    private Boolean isActive;
    private List<VoteOptionRequest> newOptions;
}
