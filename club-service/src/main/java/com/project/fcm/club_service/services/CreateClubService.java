package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;

import java.util.List;
import java.util.UUID;

public interface CreateClubService {

    CreateClubResponse createClub(CreateClubRequest request);

    CreateClubResponse getProposalById(UUID id);

    List<CreateClubResponse> getAllProposals();

    CreateClubResponse approveProposal(UUID id);

    CreateClubResponse rejectProposal(UUID id, String reason);

    void cancelProposal(UUID id);

    byte[] exportClubPdf(UUID id);
}