package com.project.fcm.club_service.services.impls;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.project.fcm.club_service.clients.UserClient;
import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.requests.MemberDraft;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.dtos.responses.UserResponse;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.messaging.EmailSender;
import com.project.fcm.club_service.messaging.NotificationSender;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubFund;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.models.CreateClubForm;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.RequestClubStatus;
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
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.net.URL;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import static com.project.fcm.club_service.utils.ExportPDFUtil.*;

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
    private final UserClient userClient;

    @Override
    @Transactional
    public CreateClubResponse createClub(CreateClubRequest request) {

        UUID founderId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));

        boolean hasPending = createClubFormRepository.existsByFounderIdAndStatus(
                founderId, RequestClubStatus.PENDING);
        if (hasPending) {
            throw new IllegalStateException("You already have a pending club proposal");
        }

        if (memberService.isPresidentOfClub(founderId, null)) {
            throw new IllegalStateException("You cannot create a new club while you are president of another club.");
        }

        if (clubRepository.existsByNameIgnoreCaseAndStatusIn(
                request.getName().trim(),
                List.of(ClubStatus.ACTIVE, ClubStatus.TRIAL))) {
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
                .rule(request.getRule())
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
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        Map<String, Object> variables = Map.of(
                                "clubName", clubForm.getName());
                        emailSender.sendEmail(founderId,
                                "[FCM SYSTEM] Club creation approval request",
                                "create-club-request",
                                variables);

                        notificationSender.sendNotificationToAdmin(
                                "New club creation request",
                                "/management/club/create/" + clubForm.getId());
                    }
                });

        return CreateClubMapper.toResponse(clubForm);
    }

    @Override
    public CreateClubResponse getProposalById(UUID id) {
        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("User not logged in"));

        boolean isAdmin = SecurityUtil.isCurrentUserAdmin();
        boolean isOwner = proposal.getFounderId().equals(currentUserId);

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

        proposal.setStatus(RequestClubStatus.APPROVED);
        proposal.getClub().setStatus(ClubStatus.ACTIVE);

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

        notificationSender.sendNotification(
                proposal.getFounderId(),
                "Your club creation request for " + proposal.getClub().getName() + " has been approve.",
                "/club/" + proposal.getClub().getId());

        Map<String, Object> variables = Map.of(
                "clubName", proposal.getClub().getName());
        emailSender.sendEmail(proposal.getFounderId(),
                "[FCM SYSTEM] Club approval",
                "approved-club-request",
                variables);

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

        proposal.setStatus(RequestClubStatus.REJECTED);
        proposal.setReason(reason != null ? reason.trim() : null);

        Club club = proposal.getClub();

        createClubFormRepository.save(proposal);

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        notificationSender.sendNotification(
                                proposal.getFounderId(),
                                "Your club creation request for "
                                        + (club != null ? club.getName() : "")
                                        + " has been rejected.",
                                null);

                        Map<String, Object> variables = Map.of(
                                "clubName", club != null ? club.getName() : "",
                                "reason", proposal.getReason());

                        emailSender.sendEmail(
                                proposal.getFounderId(),
                                "[FCM SYSTEM] Club result",
                                "reject-club-request",
                                variables);
                    }
                });

        return CreateClubMapper.toResponse(proposal);
    }

    @Override
    @Transactional
    public void cancelProposal(UUID id) {

        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));

        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        if (proposal.getStatus() != RequestClubStatus.PENDING) {
            throw new IllegalStateException("Only pending proposals can be cancelled");
        }
        if (!proposal.getFounderId().equals(currentUserId)) {
            throw new AccessDeniedException("Only the creator can cancel this proposal");
        }

        proposal.setStatus(RequestClubStatus.CANCELLED);
        proposal.setReason("Cancelled by founder");

        createClubFormRepository.save(proposal);
    }

    @Override
    public byte[] exportClubPdf(UUID id) {
        try {
            CreateClubResponse club = getProposalById(id);
            UserResponse founder = userClient.getUserById(club.getFounderId());

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, out);
            document.open();

            // ===== LOAD FONT (UNICODE – KHÔNG MẤT DẤU) =====
            BaseFont bfNormal = loadFont("fonts/times.ttf");
            BaseFont bfBold = loadFont("fonts/timesbd.ttf");

            Font fontNormal = new Font(bfNormal, 12);
            Font fontBold = new Font(bfBold, 12);
            Font fontTitle = new Font(bfBold, 16);

            // ===== TITLE =====
            Paragraph title = new Paragraph("ĐƠN XIN THÀNH LẬP CÂU LẠC BỘ", fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(Chunk.NEWLINE);

            // ===== CONTENT =====
            PdfPTable nameTable = new PdfPTable(2);
            nameTable.setWidthPercentage(100);
            nameTable.setWidths(new float[] { 4f, 1f });
            nameTable.setSpacingAfter(15);

            addParagraph(document, "Người viết:", founder.getName(), fontBold, fontNormal);

            // ===== LEFT: CLUB NAME =====
            PdfPCell nameCell = new PdfPCell();
            nameCell.setBorder(Rectangle.NO_BORDER);

            Paragraph clubName = new Paragraph();
            clubName.add(new Chunk("Tên Câu Lạc Bộ: ", fontBold));
            clubName.add(new Chunk(
                    club.getName() != null ? club.getName() : "",
                    fontNormal));
            clubName.setAlignment(Element.ALIGN_LEFT);
            nameCell.addElement(clubName);

            nameTable.addCell(nameCell);

            // ===== RIGHT: AVATAR =====
            PdfPCell avatarCell = new PdfPCell();
            avatarCell.setBorder(Rectangle.NO_BORDER);
            avatarCell.setHorizontalAlignment(Element.ALIGN_LEFT);
            Paragraph logoTitle = new Paragraph("Logo:", fontBold);
            logoTitle.setAlignment(Element.ALIGN_RIGHT);
            avatarCell.addElement(logoTitle);
            if (club.getAvatarUrl() != null && !club.getAvatarUrl().isBlank()) {
                try {
                    Image avatar = Image.getInstance(new URL(club.getAvatarUrl()));
                    avatar.scaleToFit(80, 80);
                    avatar.setAlignment(Image.ALIGN_RIGHT);
                    avatarCell.addElement(avatar);
                } catch (Exception e) {
                    // bỏ qua nếu lỗi ảnh
                }
            }

            nameTable.addCell(avatarCell);

            // ===== ADD =====
            document.add(nameTable);
            addParagraph(document, "Giới thiệu:", club.getIntroduction(), fontBold, fontNormal);
            addParagraph(document, "Lí do:", club.getPurpose(), fontBold, fontNormal);
            addParagraph(document, "Luật:", club.getRule(), fontBold, fontNormal);
            addParagraph(document, "Kế hoạch:", club.getPlan(), fontBold, fontNormal);

            // ===== MEMBERS =====
            document.add(new Paragraph("Thành viên:", fontBold));
            if (club.getMembers() != null && !club.getMembers().isEmpty()) {
                for (MemberResponse m : club.getMembers()) {

                    ClubRole role = clubRoleRepository.findById(UUID.fromString(m.getClubRole()))
                            .orElseThrow(() -> new RuntimeException("Role Not Found!"));

                    UserResponse user = userClient.getUserById(m.getUserId());

                    document.add(new Paragraph(
                            "- " + safe(user.getName())
                                    + " | " + safe(user.getCode())
                                    + " | " + safe(role.getName()),
                            fontNormal));
                }
            } else {
                document.add(new Paragraph("- Không có", fontNormal));
            }

            document.add(Chunk.NEWLINE);

            PdfPTable signTable = new PdfPTable(2);
            signTable.setWidthPercentage(100);
            signTable.setWidths(new float[] { 2.5f, 1.5f });
            signTable.setSpacingBefore(20);

            // ===== LEFT EMPTY CELL =====
            PdfPCell leftCell = new PdfPCell();
            leftCell.setBorder(Rectangle.NO_BORDER);
            signTable.addCell(leftCell);

            // ===== RIGHT CONTENT CELL =====
            PdfPCell rightCell = new PdfPCell();
            rightCell.setBorder(Rectangle.NO_BORDER);

            rightCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            rightCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

            // Date
            Paragraph date = new Paragraph(formatDateVN(club.getCreatedAt()), fontNormal);
            date.setAlignment(Element.ALIGN_CENTER);
            rightCell.addElement(date);

            // Signer title
            Paragraph signer = new Paragraph("Người sáng lập", fontBold);
            signer.setAlignment(Element.ALIGN_CENTER);
            rightCell.addElement(signer);

            // signature
            if (club.getSignatureUrl() != null && !club.getSignatureUrl().isBlank()) {
                try {
                    Image signature = Image.getInstance(new URL(club.getSignatureUrl()));
                    signature.scaleToFit(120, 60);
                    signature.setAlignment(Image.ALIGN_RIGHT);
                    document.add(signature);
                } catch (Exception ex) {
                    rightCell.addElement(new Paragraph("(Đã ký điện tử)", fontNormal));
                }
            }

            // Founder name
            Paragraph founderName = new Paragraph(founder.getName(), fontBold);
            founderName.setAlignment(Element.ALIGN_CENTER);
            rightCell.addElement(founderName);

            signTable.addCell(rightCell);

            // ===== ADD TO DOCUMENT =====
            document.add(signTable);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Export club PDF failed", e);
        }
    }

    // ==================== Các helper methods ====================

    private void validateDraftMembers(List<MemberDraft> draftMembers, UUID founderId) {

        if (draftMembers == null || draftMembers.isEmpty()) {
            throw new IllegalArgumentException("Invalid MemberList: list cannot be null or empty");
        }

        if (draftMembers.size() < 5) {
            throw new IllegalArgumentException("Invalid MemberList: club must have at least 5 members");
        }

        Set<UUID> userIds = new HashSet<>();

        int presidentCount = 0;
        int viceCount = 0;
        int treasurerCount = 0;
        boolean founderIsPresident = false;

        for (MemberDraft m : draftMembers) {

            if (m == null) {
                throw new IllegalArgumentException("Invalid MemberList: member item cannot be null");
            }

            if (m.getUserId() == null) {
                throw new IllegalArgumentException("Invalid MemberList: user cannot be null");
            }

            if (!userIds.add(m.getUserId())) {
                throw new IllegalArgumentException(
                        "Invalid MemberList: duplicate user " + m.getUserId());
            }

            if (m.getRoleId() == null) {
                throw new IllegalArgumentException(
                        "Invalid MemberList: role cannot be null for user !");
            }

            ClubRole role = clubRoleRepository.findById(m.getRoleId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Invalid MemberList: role not found"));

            switch (role.getPriority()) {
                case 0 -> { // President
                    presidentCount++;
                    if (m.getUserId().equals(founderId)) {
                        founderIsPresident = true;
                    }
                }
                case 1 -> viceCount++; // Vice President
                case 2 -> treasurerCount++; // Treasurer
            }
        }

        if (presidentCount != 1) {
            throw new IllegalArgumentException("Invalid MemberList: club must have exactly 1 president");
        }

        if (!founderIsPresident) {
            throw new IllegalArgumentException("Invalid MemberList: founder must be the president");
        }

        if (viceCount < 1) {
            throw new IllegalArgumentException("Invalid MemberList: club must have at least 1 vice president");
        }

        if (treasurerCount != 1) {
            throw new IllegalArgumentException("Invalid MemberList: club must have exactly 1 treasurer");
        }
    }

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