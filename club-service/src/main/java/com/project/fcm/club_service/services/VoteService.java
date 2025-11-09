package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.CreateVoteRequest;
import com.project.fcm.club_service.dtos.responses.VoteResponse;

import java.util.UUID;

public interface VoteService {
    public VoteResponse createVote(CreateVoteRequest request, UUID userId, UUID clubId);
}
