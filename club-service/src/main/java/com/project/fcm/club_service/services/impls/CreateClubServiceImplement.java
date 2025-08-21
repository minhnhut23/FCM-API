package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.models.CreateClubForm;
import com.project.fcm.club_service.models.User;
import com.project.fcm.club_service.models.enums.CreateClubStatus;
import com.project.fcm.club_service.repositories.CreateClubRepository;
import com.project.fcm.club_service.repositories.UserRepository;
import com.project.fcm.club_service.services.CreateClubService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CreateClubServiceImplement implements CreateClubService {

    private final CreateClubRepository clubProposalRepository;
    private final UserRepository userRepository;

    @Override
    public CreateClubResponse createProposal(CreateClubRequest request) {
        if (clubProposalRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Club proposal with this name already exists");
        }

        User founder = userRepository.findById(request.getFounderId())
                .orElseThrow(() -> new IllegalArgumentException("Founder not found"));

        if (clubProposalRepository.existsByFounder(founder)) {
            throw new IllegalArgumentException("This founder already created a proposal");
        }

        CreateClubForm proposal = CreateClubForm.fromRequest(request, founder);
        clubProposalRepository.save(proposal);

        return CreateClubForm.toResponse(proposal);
    }

    @Override
    public CreateClubResponse getProposalById(UUID id) {
        CreateClubForm proposal = clubProposalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));
        return CreateClubForm.toResponse(proposal);
    }

    @Override
    public List<CreateClubResponse> getAllProposals() {
        return clubProposalRepository.findAll().stream()
                .map(proposal -> CreateClubForm.toResponse(proposal))
                .collect(Collectors.toList());
    }

    @Override
    public CreateClubResponse approveProposal(UUID id) {
        CreateClubForm proposal = clubProposalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        proposal.setStatus(CreateClubStatus.APPROVED);
        clubProposalRepository.save(proposal);

        return CreateClubForm.toResponse(proposal);
    }

    @Override
    public CreateClubResponse rejectProposal(UUID id) {
        CreateClubForm proposal = clubProposalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        proposal.setStatus(CreateClubStatus.REJECTED);
        clubProposalRepository.save(proposal);

        return CreateClubForm.toResponse(proposal);
    }

    @Override
    public void deleteProposal(UUID id) {
        if (!clubProposalRepository.existsById(id)) {
            throw new IllegalArgumentException("Proposal not found");
        }
        clubProposalRepository.deleteById(id);
    }
}
