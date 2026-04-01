package com.project.fcm.club_service.services.impls;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.fcm.club_service.dtos.requests.MemberDraft;
import com.project.fcm.club_service.dtos.requests.UpdateMembersItemDTO;
import com.project.fcm.club_service.dtos.requests.UpdateMembersRequestDTO;
import com.project.fcm.club_service.dtos.responses.UpdateMembersResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.TreasurerBankInfo;
import com.project.fcm.club_service.models.UpdateMemberItem;
import com.project.fcm.club_service.models.UpdateMembersRequest;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;
import com.project.fcm.club_service.repositories.UpdateMembersRequestRepository;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.repositories.TreasurerBankInfoRepository;
import com.project.fcm.club_service.services.CloudinaryService;
import com.project.fcm.club_service.services.UpdateMembersService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.UpdateMembersMapper;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UpdateMembersServiceImpl implements UpdateMembersService {

    private final UpdateMembersRequestRepository updateMembersRequestRepository;
    private final MemberRepository memberRepository;
    private final ClubRepository clubRepository;
    private final ClubRoleRepository clubRoleRepository;
    private final TreasurerBankInfoRepository bankInfoRepository;
    private final CloudinaryService cloudinaryService;

    @Override
    public Page<UpdateMembersResponse> getAll(
            MemberRequestStatus status,
            Pageable pageable) {

        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can view all requests");
        }

        Page<UpdateMembersRequest> page = (status == null)
                ? updateMembersRequestRepository.findAll(pageable)
                : updateMembersRequestRepository.findByStatus(status, pageable);

        return page.map(UpdateMembersMapper::toResponse);
    }

    @Override
    public Page<UpdateMembersResponse> getByClub(
            UUID clubId,
            MemberRequestStatus status,
            Pageable pageable) {

        Page<UpdateMembersRequest> page = (status == null)
                ? updateMembersRequestRepository.findByClub_Id(clubId, pageable)
                : updateMembersRequestRepository.findByClub_IdAndStatus(
                        clubId, status, pageable);

        return page.map(UpdateMembersMapper::toResponse);
    }

    @Override
    @Transactional
    public UpdateMembersResponse createRequest(
            UUID clubId,
            UpdateMembersRequestDTO requestForm) {
        UUID senderId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("User not logged in"));

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new IllegalArgumentException("Club not found"));

        boolean hasPending = updateMembersRequestRepository
                .existsByClub_IdAndStatus(clubId, MemberRequestStatus.PENDING);

        if (hasPending) {
            throw new IllegalStateException(
                    "There is already a pending update members request for this club");
        }

        // ===== PARSE MEMBERS STRING -> LIST =====
        if (requestForm.getMembers() == null || requestForm.getMembers().isBlank()) {
            throw new IllegalArgumentException("Members is required");
        }

        List<UpdateMembersItemDTO> members = UpdateMembersMapper.jsonToMemberRequests(requestForm.getMembers().trim());
        validateUpdateMembersItems(members);

        UpdateMembersRequest request = UpdateMembersRequest.builder()
                .club(club)
                .senderId(senderId)
                .status(MemberRequestStatus.PENDING)
                .build();

        List<UpdateMemberItem> items = new ArrayList<>();

        for (UpdateMembersItemDTO dto : members) {

            ClubRole role = clubRoleRepository.findById(dto.getRoleId())
                    .orElseThrow(() -> new IllegalArgumentException("Role not found"));

            Member oldMember = dto.getOldMemberId() == null
                    ? null
                    : memberRepository.findById(dto.getOldMemberId())
                            .orElseThrow(() -> new IllegalArgumentException("Old member not found"));
            UUID currentRoleId = oldMember.getClubRole().getId();

            if (!currentRoleId.equals(dto.getRoleId())) {
                throw new IllegalArgumentException(
                        "RoleId does not match old member's current role");
            }
            Member newMember = dto.getNewMemberId() == null
                    ? null
                    : memberRepository.findById(dto.getNewMemberId())
                            .orElseThrow(() -> new IllegalArgumentException("New member not found"));

            items.add(UpdateMemberItem.builder()
                    .request(request)
                    .role(role)
                    .oldMember(oldMember)
                    .newMember(newMember)
                    .build());
        }

        request.setItems(items);

        // ===== FILE =====
        MultipartFile signatureFile = requestForm.getSignatureFile();
        if (signatureFile != null && !signatureFile.isEmpty()) {
            request.setSignatureUrl(
                    cloudinaryService.uploadImage(signatureFile));
        }

        updateMembersRequestRepository.save(request);

        return UpdateMembersMapper.toResponse(request);
    }

    @Override
    @Transactional
    public UpdateMembersResponse updateRequest(
            UUID requestId,
            UpdateMembersRequestDTO form) {

        UpdateMembersRequest request = updateMembersRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Update members request not found"));

        if (request.getStatus() != MemberRequestStatus.PENDING) {
            throw new IllegalStateException("Only PENDING request can be updated");
        }

        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("User not logged in"));

        if (!request.getSenderId().equals(currentUserId)) {
            throw new AccessDeniedException("No permission to update this request");
        }

        // ===== PARSE members STRING → LIST =====
        String raw = form.getMembers();

        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Members is empty");
        }

        String cleanJson = raw.trim().replace("\uFEFF", "");

        List<UpdateMembersItemDTO> members;
        try {
            ObjectMapper mapper = new ObjectMapper();
            members = mapper.readValue(
                    cleanJson,
                    new TypeReference<List<UpdateMembersItemDTO>>() {
                    });
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid members format", e);
        }

        validateUpdateMembersItems(members);

        // ===== CLEAR OLD ITEMS =====
        request.getItems().clear();

        for (UpdateMembersItemDTO dto : members) {

            ClubRole role = clubRoleRepository.findById(dto.getRoleId())
                    .orElseThrow(() -> new IllegalArgumentException("Role not found"));

            Member oldMember = dto.getOldMemberId() == null
                    ? null
                    : memberRepository.findById(dto.getOldMemberId())
                            .orElseThrow(() -> new IllegalArgumentException("Old member not found"));

            Member newMember = dto.getNewMemberId() == null
                    ? null
                    : memberRepository.findById(dto.getNewMemberId())
                            .orElseThrow(() -> new IllegalArgumentException("New member not found"));

            request.getItems().add(
                    UpdateMemberItem.builder()
                            .request(request)
                            .role(role)
                            .oldMember(oldMember)
                            .newMember(newMember)
                            .build());
        }

        // ===== UPDATE FILE IF PROVIDED =====
        MultipartFile signatureFile = form.getSignatureFile();
        if (signatureFile != null && !signatureFile.isEmpty()) {
            request.setSignatureUrl(
                    cloudinaryService.uploadImage(signatureFile));
        }

        updateMembersRequestRepository.save(request);

        return UpdateMembersMapper.toResponse(request);
    }

    @Override
    @Transactional
    public UpdateMembersResponse approve(UUID requestId) {

        // 1. Check quyền
        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can approve update members request");
        }

        // 2. Lấy request
        UpdateMembersRequest request = updateMembersRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        if (request.getStatus() != MemberRequestStatus.PENDING) {
            throw new IllegalStateException("Request already processed");
        }

        Club club = request.getClub();

        // 3. Lấy role MEMBER
        ClubRole memberRole = clubRoleRepository
                .findByClubAndPriority(club, 4)
                .orElseThrow(() -> new IllegalStateException("MEMBER role not found"));

        // 4. Gom tất cả newMemberId (để phân biệt đổi role vs rời role)
        Set<UUID> newMemberIds = request.getItems().stream()
                .map(UpdateMemberItem::getNewMember)
                .filter(Objects::nonNull)
                .map(Member::getId)
                .collect(Collectors.toSet());

        // 5. Xử lý từng item
        for (UpdateMemberItem item : request.getItems()) {

            ClubRole targetRole = item.getRole();
            Member oldMember = item.getOldMember();
            Member newMember = item.getNewMember();

            // Case old == new → giữ nguyên
            if (oldMember != null && newMember != null
                    && oldMember.getId().equals(newMember.getId())) {
                continue;
            }

            // 5.1 Old member rời role (CHỈ khi có người thay & không đổi role)
            if (oldMember != null
                    && newMember != null
                    && !newMemberIds.contains(oldMember.getId())) {

                oldMember.setClubRole(memberRole);
                memberRepository.save(oldMember);
            }

            // 5.2 New member nhận role
            if (newMember != null) {
                newMember.setClubRole(targetRole);
                memberRepository.save(newMember);

                // 5.3 XỬ LÝ TREASURER
                if (targetRole.getPriority() == 2) {
                    TreasurerBankInfo bankInfo = bankInfoRepository
                            .findByTreasurer(newMember)
                            .orElseGet(() -> {
                                TreasurerBankInfo info = new TreasurerBankInfo();
                                info.setTreasurer(newMember);
                                return info;
                            });

                    bankInfoRepository.save(bankInfo);
                }
            }
        }
        // 6. Update status request
        request.setStatus(MemberRequestStatus.APPROVED);
        updateMembersRequestRepository.save(request);

        return UpdateMembersMapper.toResponse(request);
    }

    @Override
    @Transactional
    public UpdateMembersResponse reject(UUID requestId, String reason) {

        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can reject update members request");
        }

        UpdateMembersRequest request = updateMembersRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        if (request.getStatus() != MemberRequestStatus.PENDING) {
            throw new IllegalStateException("Request already processed");
        }

        request.setStatus(MemberRequestStatus.REJECTED);
        request.setRejectReason(reason);

        updateMembersRequestRepository.save(request);

        return UpdateMembersMapper.toResponse(request);
    }

    @Override
    @Transactional
    public UpdateMembersResponse cancel(UUID requestId) {

        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("User not logged in"));

        UpdateMembersRequest request = updateMembersRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        if (!request.getSenderId().equals(currentUserId)) {
            throw new AccessDeniedException("Only sender can cancel this request");
        }

        if (request.getStatus() != MemberRequestStatus.PENDING) {
            throw new IllegalStateException("Only pending request can be canceled");
        }

        request.setStatus(MemberRequestStatus.CANCELED);
        updateMembersRequestRepository.save(request);

        return UpdateMembersMapper.toResponse(request);
    }

    @Override
    public UpdateMembersResponse getById(UUID requestId) {

        UpdateMembersRequest request = updateMembersRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Update members request not found"));

        return UpdateMembersMapper.toResponse(request);
    }

    private void validateUpdateMembersItems(List<UpdateMembersItemDTO> members) {

        Map<UUID, UUID> memberToRole = new HashMap<>();

        for (UpdateMembersItemDTO dto : members) {

            UUID roleId = dto.getRoleId();
            UUID oldId = dto.getOldMemberId();
            UUID newId = dto.getNewMemberId();

            // Rule 1: role không được trống sau update
            if (oldId == null && newId == null) {
                throw new IllegalStateException(
                        "Role " + roleId + " must have a member");
            }

            // Member thực sự giữ role sau update
            UUID effectiveMemberId = (newId != null) ? newId : oldId;

            // Rule 2: 1 member chỉ được giữ 1 role
            UUID existedRole = memberToRole.putIfAbsent(effectiveMemberId, roleId);
            if (existedRole != null) {

                Member member = memberRepository.findById(effectiveMemberId)
                        .orElseThrow(() -> new IllegalStateException(
                                "Member not found: " + effectiveMemberId));

                throw new IllegalStateException(
                        "Member '" + member.getName()
                                + "' cannot be assigned to multiple roles");
            }
        }
    }

}