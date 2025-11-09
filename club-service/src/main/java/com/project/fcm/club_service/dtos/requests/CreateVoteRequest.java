package com.project.fcm.club_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CreateVoteRequest {
    private String name;
    private Boolean isElection;
    private List<VoteOptionRequest> options;
}
