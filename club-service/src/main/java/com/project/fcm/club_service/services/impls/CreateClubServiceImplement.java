package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.requests.MemberDraft;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.messaging.EmailSender;
import com.project.fcm.club_service.messaging.NotificationSender;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubFund;
import com.project.fcm.club_service.models.CreateClubForm;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.CreateClubStatus;
import com.project.fcm.club_service.repositories.ClubFundRepository;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.repositories.CreateClubRepository;
import com.project.fcm.club_service.services.CloudinaryService;
import com.project.fcm.club_service.services.CreateClubService;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.CreateClubMapper;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
    private final NotificationSender notificationSender;
    private final MemberService memberService;

    @Override
    @Transactional
    public CreateClubResponse createClub(CreateClubRequest request) {

        UUID founderId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));

        boolean hasPending = createClubFormRepository.existsByFounderIdAndStatus(
                founderId, CreateClubStatus.PENDING);
        if (hasPending) {
            throw new IllegalStateException("You already have a pending club proposal");
        }

        if (memberService.isPresidentOfClub(founderId, null)) {
            throw new IllegalStateException("You cannot create a new club while you are president of another club.");
        }

        if (clubRepository.findByName(request.getName().trim()).isPresent()) {
            throw new IllegalArgumentException("Club name already exists");
        }

        // Validate avatar & signature
        validateImageFile(request.getAvatarFile());
        validateImageFile(request.getSignatureFile());

        // Validate rule & plan text
        if (request.getRule() == null || request.getRule().isBlank()) {
            throw new IllegalArgumentException("Rule text is required");
        }
        if (request.getPlan() == null || request.getPlan().isBlank()) {
            throw new IllegalArgumentException("Plan text is required");
        }

        List<MemberDraft> draftMembers = CreateClubMapper.jsonToMemberRequests(request.getMembersJson());
        validateDraftMembers(draftMembers, founderId);

        // Upload avatar & signature
        String avatarUrl = cloudinaryService.uploadImage(request.getAvatarFile());
        String signatureUrl = cloudinaryService.uploadImage(request.getSignatureFile());

        // Create DRAFT club
        Club club = Club.builder()
                .name(request.getName())
                .status(ClubStatus.DRAFT)
                .introduction(request.getIntroduction())
                .avatarUrl(avatarUrl)
                .build();
        clubRepository.save(club);

        // Create proposal
        CreateClubForm clubForm = CreateClubMapper.fromRequest(
                request,
                founderId,
                club,
                avatarUrl,
                signatureUrl);

        createClubFormRepository.save(clubForm);

        // Notify admin & founder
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
    @Transactional
    public CreateClubResponse approveProposal(UUID id) {
        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can approve proposals");
        }

        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        proposal.setStatus(CreateClubStatus.ACCEPTED);
        proposal.getClub().setStatus(ClubStatus.TRIAL);

        List<MemberDraft> memberRequests = CreateClubMapper.jsonToMemberRequests(proposal.getDraftMembersJson());

        List<UUID> memberIds = memberService.createMembersFromDraft(memberRequests, proposal.getClub());

        ClubFund fund = new ClubFund();
        fund.setClub(proposal.getClub());
        clubFundRepository.save(fund);

        conversationSender.sendCreateConversationRequest(
                proposal.getClub().getName(),
                proposal.getClub().getAvatarUrl(),
                memberIds);

        createClubFormRepository.save(proposal);

        return CreateClubMapper.toResponse(proposal);
    }

    @Override
    @Transactional
    public CreateClubResponse rejectProposal(UUID id, String reason) {
        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can reject proposals");
        }

        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        proposal.setStatus(CreateClubStatus.REJECTED);
        proposal.setReason(reason != null ? reason.trim() : null);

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

    // ==================== Các helper methods ====================

    private void validateDraftMembers(List<MemberDraft> draftMembers, UUID founderId) {

        if (draftMembers == null || draftMembers.isEmpty()) {
            throw new IllegalArgumentException("Invalid MemberList: list cannot be null or empty");
        }

        Set<UUID> userIds = new HashSet<>();
        boolean founderIsPresident = false;

        for (MemberDraft m : draftMembers) {

            if (m == null) {
                throw new IllegalArgumentException("Invalid MemberList: member item cannot be null");
            }

            if (m.getUserId() == null) {
                throw new IllegalArgumentException("Invalid MemberList: userId cannot be null");
            }

            if (!userIds.add(m.getUserId())) {
                throw new IllegalArgumentException("Invalid MemberList: duplicate userId " + m.getUserId());
            }

            if (m.getRoleId() == null) {
                throw new IllegalArgumentException(
                        "Invalid MemberList: roleId cannot be null for userId " + m.getUserId());
            }

            if (!clubRoleRepository.existsById(m.getRoleId())) {
                throw new IllegalArgumentException(
                        "Invalid MemberList: role not found with id " + m.getRoleId());
            }

            if (m.getUserId().equals(founderId)) {
                founderIsPresident = clubRoleRepository.findById(m.getRoleId())
                        .map(r -> r.getName().equalsIgnoreCase("president"))
                        .orElse(false);
            }
        }

        if (!founderIsPresident) {
            throw new IllegalArgumentException("Invalid MemberList: founder must have president role");
        }
    }

    // Validate: Rule = ruleText OR ruleFile
    // private void validateRequiredFiles(String ruleText, MultipartFile ruleFile,
    // MultipartFile planFile) {

    // boolean hasRuleText = ruleText != null && !ruleText.isBlank();
    // boolean hasRuleFile = (ruleFile != null && !ruleFile.isEmpty());
    // boolean hasPlanFile = (planFile != null && !planFile.isEmpty());

    // if (!hasRuleText && !hasRuleFile) {
    // throw new IllegalArgumentException("Rule is required either as text or as a
    // file.");
    // }

    // if (!hasPlanFile) {
    // throw new IllegalArgumentException("Plan file is required.");
    // }
    // }

    private void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty())
            return;

        String contentType = file.getContentType();
        if (contentType == null ||
                !(contentType.equals("image/png")
                        || contentType.equals("image/jpeg"))) {
            throw new IllegalArgumentException("Avatar/Signature must be PNG or JPEG");
        }
    }

    // private void validateDocumentFile(MultipartFile file) {
    // if (file == null || file.isEmpty())
    // return;

    // String contentType = file.getContentType();
    // if (contentType == null ||
    // !(contentType.equals("application/pdf")
    // || contentType.equals("application/msword")
    // || contentType
    // .equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document")))
    // {
    // throw new IllegalArgumentException("Rule/Plan must be PDF or Word file");
    // }
    // }

}