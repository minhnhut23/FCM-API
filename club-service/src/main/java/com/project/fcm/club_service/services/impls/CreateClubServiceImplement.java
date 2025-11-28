package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.clients.UserClient;
import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.requests.MemberRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.dtos.responses.UserResponse;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.messaging.EmailSender;
import com.project.fcm.club_service.messaging.NotificationSender;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubDocument;
import com.project.fcm.club_service.models.ClubFund;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.models.CreateClubForm;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.CreateClubStatus;
import com.project.fcm.club_service.models.enums.DocumentType;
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

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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
    private final UserClient userClient;
    private final NotificationSender notificationSender;

    @Override
    public CreateClubResponse createClub(CreateClubRequest request) {
        // --- Lấy user hiện tại ---
        UUID founderId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));

        // --- 1 user chỉ có 1 đơn tạo trong giai đoạn đợi ---
        boolean hasPending = createClubFormRepository.existsByFounderIdAndStatus(
                founderId, CreateClubStatus.PENDING);
        if (hasPending) {
            throw new IllegalStateException("You already have a pending club proposal");
        }

        // --- Nếu đã là president của clb khác thì k tạo đc ---
        boolean isPresident = memberRepository.existsByUserIdAndClubRole_NameIgnoreCase(founderId, "PRESIDENT");
        if (isPresident) {
            throw new IllegalStateException("You cannot create a new club while you are president of another club.");
        }

        // --- Kiểm tra tên club trùng ---
        if (createClubFormRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Club name already exists");
        }

        // --- Validate bắt buộc có rule và plan ---
        validateRequiredFiles(request.getRule(), request.getFiles());

        // --- Validate draft members ---
        List<MemberRequest> draftMembers = CreateClubMapper.jsonToMemberRequests(request.getMembersJson());
        validateDraftMembers(draftMembers, founderId);

        // --- Upload avatar ---
        String avatarUrl = null;
        if (request.getAvatarFile() != null) {
            avatarUrl = cloudinaryService.uploadImage(request.getAvatarFile());
        }

        // --- Tạo Club DRAFT ---
        Club club = Club.builder()
                .name(request.getName())
                .status(ClubStatus.DRAFT)
                .introduction(request.getIntroduction())
                .avatarURL(avatarUrl)
                .build();
        clubRepository.save(club);

        // --- Tạo CreateClubForm ---
        CreateClubForm clubForm = CreateClubMapper.fromRequest(
                request,
                founderId,
                club,
                new ArrayList<>(),
                avatarUrl);

        // --- Upload và phân loại các tài liệu ---
        List<ClubDocument> documents = uploadAndClassifyDocuments(request.getFiles(), clubForm);

        // --- Upload signature (nếu có) ---
        if (request.getSignature() != null) {
            String signatureUrl = cloudinaryService.uploadImage(request.getSignature());
            ClubDocument signatureDoc = ClubDocument.builder()
                    .fileName(request.getSignature().getOriginalFilename())
                    .fileURL(signatureUrl)
                    .fileType(request.getSignature().getContentType())
                    .type(DocumentType.SIGNATURE)
                    .createClubForm(clubForm)
                    .build();
            documents.add(signatureDoc);
        }

        clubForm.setDocuments(documents);
        createClubFormRepository.save(clubForm);

        // --- Gửi email thông báo ---
        Map<String, Object> variables = Map.of(
                "clubName", clubForm.getName(),
                "clubDescription", clubForm.getIntroduction());
        emailSender.sendEmail(founderId,
                "Thông báo thành lập CLB mới",
                "create-club-request",
                variables);
        notificationSender.sendNotificationToAdmin(
                "Thông báo thành lập CLB mới",
                null);

        return CreateClubMapper.toResponse(clubForm);
    }

    @Override
    public CreateClubResponse getProposalById(UUID id) {

        // --- Lấy proposal hiện tại ---
        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        // --- Lấy user hiện tại ---
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("User not logged in"));

        boolean isAdmin = SecurityUtil.isCurrentUserAdmin();
        boolean isOwner = proposal.getFounderId().equals(currentUserId);

        // --- Chỉ admin hoặc người tạo được xem ---
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You are not allowed to view this proposal");
        }

        return CreateClubMapper.toResponse(proposal);
    }

    @Override
    public List<CreateClubResponse> getAllProposals() {
        UUID currentUserId = SecurityUtil.getCurrentUserId().orElse(null);
        boolean isAdmin = SecurityUtil.isCurrentUserAdmin();

        if (isAdmin) {
            return createClubFormRepository.findAll().stream()
                    .map(CreateClubMapper::toBasicResponse)
                    .collect(Collectors.toList());
        } else if (currentUserId != null) {
            return createClubFormRepository.findByFounderId(currentUserId).stream()
                    .map(CreateClubMapper::toBasicResponse)
                    .collect(Collectors.toList());
        } else {
            throw new AccessDeniedException("You are not allowed to view proposals");
        }
    }

    @Override
    public CreateClubResponse approveProposal(UUID id) {
        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can approve proposals");
        }

        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        proposal.setStatus(CreateClubStatus.ACCEPTED);
        proposal.getClub().setStatus(ClubStatus.TRIAL);

        List<MemberRequest> memberRequests = CreateClubMapper.jsonToMemberRequests(proposal.getDraftMembersJson());

        List<Member> members = memberRequests.stream()
                .map(mr -> {
                    UserResponse user = userClient.getUserById(mr.getUserId());
                    ClubRole role = null;
                    if (mr.getRoleId() != null) {
                        role = new ClubRole();
                        role.setId(mr.getRoleId());
                    }
                    return Member.builder()
                            .userId(mr.getUserId())
                            .name(user.getName())
                            .code(user.getCode())
                            .clubRole(role)
                            .status(MemberStatus.ACTIVE)
                            .club(proposal.getClub())
                            .build();
                })
                .collect(Collectors.toList());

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
                memberIds);

        return CreateClubMapper.toResponse(proposal);
    }

    @Override
    public CreateClubResponse rejectProposal(UUID id) {
        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can reject proposals");
        }

        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        proposal.setStatus(CreateClubStatus.REJECTED);
        createClubFormRepository.save(proposal);

        return CreateClubMapper.toResponse(proposal);
    }

    @Override
    public void cancelProposal(UUID id) {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));

        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        if (!proposal.getFounderId().equals(currentUserId)) {
            throw new AccessDeniedException("Only the creator can cancel this proposal");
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

    private void validateRequiredFiles(String requestRuleText, MultipartFile[] files) {
        boolean hasRuleText = requestRuleText != null && !requestRuleText.isBlank();
        boolean hasRuleFile = false;
        boolean hasPlanFile = false;

        if (files != null) {
            for (MultipartFile file : files) {
                String lowerName = file.getOriginalFilename().toLowerCase();
                if (lowerName.contains("rule"))
                    hasRuleFile = true;
                if (lowerName.contains("plan"))
                    hasPlanFile = true;
            }
        }

        if (!hasRuleText && !hasRuleFile) {
            throw new IllegalArgumentException("Rule is required either as text or as a file.");
        }

        if (!hasPlanFile) {
            throw new IllegalArgumentException("Plan file is required.");
        }
    }

    private List<ClubDocument> uploadAndClassifyDocuments(MultipartFile[] files, CreateClubForm clubForm) {
        List<ClubDocument> documents = new ArrayList<>();
        if (files != null) {
            for (MultipartFile file : files) {
                String fileUrl = cloudinaryService.uploadImage(file);
                String lowerName = file.getOriginalFilename().toLowerCase();
                DocumentType type = DocumentType.OTHER;

                if (lowerName.contains("rule")) {
                    type = DocumentType.RULE;
                } else if (lowerName.contains("plan")) {
                    type = DocumentType.PLAN;
                }

                ClubDocument doc = ClubDocument.builder()
                        .fileName(file.getOriginalFilename())
                        .fileURL(fileUrl)
                        .fileType(file.getContentType())
                        .type(type)
                        .createClubForm(clubForm)
                        .build();
                documents.add(doc);
            }
        }
        return documents;
    }

}
