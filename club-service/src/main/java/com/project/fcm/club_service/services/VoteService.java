//package com.project.fcm.club_service.services;
//
//import com.project.fcm.club_service.dtos.requests.CreateVoteRequest;
//import com.project.fcm.club_service.dtos.requests.UpdateVoteRequest;
//import com.project.fcm.club_service.dtos.responses.GetVoteResponse;
//import com.project.fcm.club_service.dtos.responses.VoteResponse;
//import org.springframework.data.domain.Page;
//
//import java.util.UUID;
//
//public interface VoteService {
//    VoteResponse createVote(CreateVoteRequest request, UUID userId, UUID clubId);
//
//    Page<GetVoteResponse> getAllVotesByClub(int page, int size, UUID userId, UUID clubId);
//
//    VoteResponse getVoteById(UUID userId, UUID clubId, UUID voteId);
//
//    VoteResponse voting(UUID userId, UUID clubId, UUID voteId, UUID optionId);
//
//    VoteResponse updateVoteOption(UUID userId, UUID clubId, UUID voteId, UpdateVoteRequest request);
//}
