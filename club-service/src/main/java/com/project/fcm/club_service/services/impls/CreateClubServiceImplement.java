package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.requests.MemberRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.messaging.EmailSender;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubDocument;
import com.project.fcm.club_service.models.ClubFund;
import com.project.fcm.club_service.models.CreateClubForm;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.*;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.CreateClubStatus;
import com.project.fcm.club_service.models.enums.MemberStatus;
import com.project.fcm.club_service.repositories.ClubFundRepository;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.repositories.CreateClubRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.services.CloudinaryService;
import com.project.fcm.club_service.services.CreateClubService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.CreateClubMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CreateClubServiceImplement implements CreateClubService {

    private final CreateClubRepository createClubFormRepository;
    private final ClubRepository clubRepository;
    private final ClubRoleRepository clubRoleRepository;
    private final CloudinaryService cloudinaryService;
    private final EmailSender emailSender;
    private final ClubFundRepository clubFundRepository;
    private final ConversationSender conversationSender;
    private final MemberRepository memberRepository;

    @Override
    public CreateClubResponse createClub(CreateClubRequest request) {
        // --- Kiểm tra tên club trùng ---
        if (createClubFormRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Club name already exists");
        }

        // --- Lấy user hiện tại ---
        UUID founderId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));

        // --- Validate membersJson trước khi tạo club ---
        List<MemberRequest> draftMembers = CreateClubMapper.jsonToMemberRequests(request.getMembersJson());

        // --- Validate List<MemberRequest> ---
        validateDraftMembers(draftMembers, founderId);

        // --- Upload avatar & background ---
        String avatarUrl = null;
        if (request.getAvatarFile() != null) {
            avatarUrl = cloudinaryService.uploadImage(request.getAvatarFile());
        }

        // --- Tạo Club (DRAFT) ---
        Club club = Club.builder()
                .name(request.getName())
                .status(ClubStatus.DRAFT)
                .introduction(request.getIntroduction())
                .avatarURL(avatarUrl)
                .build();
        clubRepository.save(club);

        // --- Tạo CreateClubForm, lưu trực tiếp membersJson ---
        CreateClubForm clubForm = CreateClubMapper.fromRequest(
                request,
                founderId,
                club,
                new ArrayList<>(), // documents sẽ thêm sau
                avatarUrl);

        // --- Upload tài liệu ---
        List<ClubDocument> documents = new ArrayList<>();
        if (request.getFiles() != null && request.getFiles().length > 0) {
            documents.addAll(Arrays.stream(request.getFiles())
                    .map(file -> {
                        String fileUrl = cloudinaryService.uploadImage(file);
                        return ClubDocument.builder()
                                .fileName(file.getOriginalFilename())
                                .fileURL(fileUrl)
                                .fileType(file.getContentType())
                                .createClubForm(clubForm)
                                .build();
                    }).toList());

        }

        // --- Upload signature (nếu có) ---
        if (request.getSignature() != null) {
            String signatureUrl = cloudinaryService.uploadImage(request.getSignature());
            ClubDocument signatureDoc = ClubDocument.builder()
                    .fileName(request.getSignature().getOriginalFilename())
                    .fileURL(signatureUrl)
                    .fileType(request.getSignature().getContentType())
                    .createClubForm(clubForm)
                    .build();
            documents.add(signatureDoc);
        }

        // --- Gán documents cho form ---
        clubForm.setDocuments(documents);

        // --- Lưu form ---
        createClubFormRepository.save(clubForm);

        // --- Gửi email ---
        Map<String, Object> variables = Map.of(
                "clubName", clubForm.getName(),
                "clubDescription", clubForm.getIntroduction());

        emailSender.sendEmail(founderId,
                "Thông báo thành lập CLB mới",
                "create-club-request",
                variables);

        // --- Trả về response ---
        return CreateClubMapper.toResponse(clubForm);
    }

    @Override
    public CreateClubResponse getProposalById(UUID id) {
        // --- Lấy CreateClubForm từ database ---
        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        // --- Mapper sẽ tự đọc draftMembersJson sang danh sách member ---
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

        List<Member> members = CreateClubMapper.toDraftMemberList(
                CreateClubMapper.jsonToMemberRequests(proposal.getDraftMembersJson()),
                proposal.getClub());
        members.forEach(m -> m.setStatus(MemberStatus.ACTIVE));
        memberRepository.saveAll(members);
        createClubFormRepository.save(proposal);

        ClubFund fund = new ClubFund();
        fund.setClub(proposal.getClub());
        clubFundRepository.save(fund);

        List<UUID> memberIds = proposal.getClub().getMembers()
                .stream()
                .map(Member::getUserId)
                .toList();

        conversationSender.sendCreateConversationRequest(
                proposal.getClub().getName(),
                proposal.getClub().getAvatarURL(),
                memberIds
        );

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

    private void validateDraftMembers(List<MemberRequest> draftMembers, UUID founderId) {
        if (draftMembers == null || draftMembers.isEmpty()) {
            throw new IllegalArgumentException("Members list cannot be empty");
        }

        Set<UUID> userIds = new HashSet<>();
        boolean founderIsPresident = false;

        for (MemberRequest m : draftMembers) {
            // Kiểm tra userId trùng
            if (!userIds.add(m.getUserId())) {
                throw new IllegalArgumentException("Duplicate userId: " + m.getUserId());
            }

            // Kiểm tra role tồn tại
            if (m.getRoleId() != null && !clubRoleRepository.existsById(m.getRoleId())) {
                throw new IllegalArgumentException("Role not found: " + m.getRoleId());
            }

            // Founder phải có role president
            if (m.getUserId().equals(founderId)) {
                founderIsPresident = clubRoleRepository.findById(m.getRoleId())
                        .map(r -> r.getName().equalsIgnoreCase("president"))
                        .orElse(false);
            }
        }

        if (!founderIsPresident) {
            throw new IllegalArgumentException("Founder must have president role");
        }
    }

}
