package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.messaging.EmailSender;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.CreateClubForm;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.CreateClubStatus;
import com.project.fcm.club_service.repositories.CreateClubRepository;
import com.project.fcm.club_service.services.CreateClubService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.CreateClubMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CreateClubServiceImplement implements CreateClubService {

    private final CreateClubRepository createClubFormRepository;
    private final EmailSender emailSender;

    @Override
    public CreateClubResponse createClub(CreateClubRequest request) {
        // Check trùng tên
        if (createClubFormRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Club name already exists");
        }

        // Lấy founderId từ context thay vì controller truyền vào
        UUID founderId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User chưa đăng nhập"));

        // Tạo club ảo (draft)
        Club draftClub = Club.builder()
                .name(request.getName())
                .status(ClubStatus.DRAFT)
                .numberOfMember(0)
                .introduction(request.getIntroduction())
                .build();

        // Tạo CreateClubForm
        CreateClubForm clubForm = CreateClubForm.builder()
                .name(request.getName())
                .introduction(request.getIntroduction())
                .purpose(request.getPurpose())
                .rule(request.getRule())
                .plan(request.getRule())
                .avatarUrl(request.getAvatarUrl())
                .status(CreateClubStatus.PENDING)
                .founderId(founderId) // lấy từ SecurityUtil
                .club(draftClub)
                .build();

        createClubFormRepository.save(clubForm);

        System.out.println("======================= save club");

        emailSender.sendEmail(
                founderId,
                "Đơn thành lập CLB mới",
                "create-club-request",
                Map.of(
                        "clubName", clubForm.getName(),
                        "clubDescription", clubForm.getIntroduction()
                )
        );

        return CreateClubMapper.toResponse(clubForm);
    }

    @Override
    public CreateClubResponse getProposalById(UUID id) {
        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));
        return CreateClubMapper.toResponse(proposal);
    }

    @Override
    public List<CreateClubResponse> getAllProposals() {
        return createClubFormRepository.findAll().stream()
                .map(CreateClubMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CreateClubResponse approveProposal(UUID id) {
        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        proposal.setStatus(CreateClubStatus.ACCEPTED);
        proposal.getClub().setStatus(ClubStatus.ACTIVE); // club ảo thành active
        createClubFormRepository.save(proposal);

        return CreateClubMapper.toResponse(proposal);
    }

    @Override
    public CreateClubResponse rejectProposal(UUID id) {
        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        proposal.setStatus(CreateClubStatus.REJECTED);
        createClubFormRepository.save(proposal);

        return CreateClubMapper.toResponse(proposal);
    }

    @Override
    public void cancelProposal(UUID id) {
        if (!createClubFormRepository.existsById(id)) {
            throw new IllegalArgumentException("Proposal not found");
        }
        createClubFormRepository.deleteById(id);
    }
}
