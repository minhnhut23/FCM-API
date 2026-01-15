package com.project.fcm.club_service.services.impls;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.fcm.club_service.dtos.requests.UpdateClubRequestDTO;
import com.project.fcm.club_service.dtos.responses.UpdateClubResponse;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.UpdateClubRequest;
import com.project.fcm.club_service.models.enums.RequestClubStatus;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.UpdateClubRequestRepository;
import com.project.fcm.club_service.services.CloudinaryService;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.services.UpdateClubService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.UpdateClubMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateClubServiceImpl implements UpdateClubService {

    private final UpdateClubRequestRepository requestRepository;
    private final ClubRepository clubRepository;
    private final MemberService memberService;
    private final CloudinaryService cloudinaryService;
    private final ConversationSender conversationSender;

    // ================= USER =================

    @Override
    public UpdateClubResponse createUpdateRequest(UUID clubId, UpdateClubRequestDTO request) {

        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new AccessDeniedException("Please login"));

        if (!SecurityUtil.isCurrentUserAdmin()
                && !memberService.isPresidentOfClub(userId, clubId)) {
            throw new AccessDeniedException("No permission");
        }

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("Club not found"));

        boolean existsPending = requestRepository
                .existsByClub_IdAndStatus(clubId, RequestClubStatus.PENDING);

        if (existsPending) {
            throw new IllegalStateException("There is already a pending update request");
        }

        // ===== Signature bắt buộc =====
        if (request.getSignatureFile() == null) {
            throw new IllegalArgumentException("Signature is required");
        }

        // ===== NORMALIZE NAME =====
        String newName = request.getName() != null
                ? request.getName().trim()
                : null;

        if (newName != null
                && !newName.equalsIgnoreCase(club.getName())
                && clubRepository.existsByNameIgnoreCase(newName)) {
            throw new IllegalArgumentException("Club name already exists");
        }

        UpdateClubRequest entity = UpdateClubRequest.builder()
                .club(club)
                .senderId(userId)
                .status(RequestClubStatus.PENDING)
                .name(newName)
                .introduction(request.getIntroduction())
                .rule(request.getRule())
                .avatarUrl(
                        request.getAvatarFile() != null
                                ? cloudinaryService.uploadImage(request.getAvatarFile())
                                : null)
                .backgroundUrl(
                        request.getBackgroundFile() != null
                                ? cloudinaryService.uploadImage(request.getBackgroundFile())
                                : null)
                // ===== Signature =====
                .signatureUrl(
                        cloudinaryService.uploadDocument(request.getSignatureFile()))
                .build();

        requestRepository.save(entity);

        return UpdateClubMapper.toResponse(entity);
    }

    // ================= QUERY =================

    @Override
    @Transactional(readOnly = true)
    public UpdateClubResponse getDetail(UUID requestId) {

        UpdateClubRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Request not found"));

        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new AccessDeniedException("Please login"));

        if (!SecurityUtil.isCurrentUserAdmin()
                && !memberService.isPresidentOfClub(userId, request.getClub().getId())) {
            throw new AccessDeniedException("No permission");
        }

        return UpdateClubMapper.toResponse(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UpdateClubResponse> getByClub(UUID clubId) {

        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new AccessDeniedException("Please login"));

        if (!SecurityUtil.isCurrentUserAdmin()
                && !memberService.isPresidentOfClub(userId, clubId)) {
            throw new AccessDeniedException("No permission");
        }

        return requestRepository.findByClub_Id(clubId)
                .stream()
                .map(UpdateClubMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UpdateClubResponse> getAll(RequestClubStatus status, Pageable pageable) {

        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Admin only");
        }

        if (status == null) {
            return requestRepository.findAll(pageable)
                    .map(UpdateClubMapper::toResponse);
        }

        return requestRepository.findByStatus(status, pageable)
                .map(UpdateClubMapper::toResponse);
    }

    @Override
    public void cancel(UUID requestId) {

        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new AccessDeniedException("Please login"));

        UpdateClubRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Request not found"));

        if (!request.getSenderId().equals(userId)) {
            throw new AccessDeniedException("No permission");
        }

        request.setStatus(RequestClubStatus.CANCELLED);
    }

    @Override
    public void approve(UUID requestId) {

        UpdateClubRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Request not found"));

        SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new AccessDeniedException("Please login"));

        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can approve update request");
        }

        Club club = request.getClub();

        if (request.getName() != null
                && !request.getName().equalsIgnoreCase(club.getName())) {

            conversationSender.sendUpdateConversationRequest(
                    club.getName(), // old name
                    request.getName(), // new name
                    club.getAvatarUrl());
        }

        applyUpdateToClub(request);
        request.setStatus(RequestClubStatus.APPROVED);
    }

    @Override
    public void reject(UUID requestId, String reason) {

        UpdateClubRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Request not found"));

        SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new AccessDeniedException("Please login"));

        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can reject update request");
        }

        request.setStatus(RequestClubStatus.REJECTED);
        request.setRejectReason(reason);
    }

    // ================= PRIVATE =================

    private void applyUpdateToClub(UpdateClubRequest request) {

        Club club = request.getClub();

        if (request.getName() != null)
            club.setName(request.getName());

        if (request.getIntroduction() != null)
            club.setIntroduction(request.getIntroduction());

        if (request.getRule() != null)
            club.setRule(request.getRule());

        if (request.getAvatarUrl() != null)
            club.setAvatarUrl(request.getAvatarUrl());

        if (request.getBackgroundUrl() != null)
            club.setBackgroundUrl(request.getBackgroundUrl());

        clubRepository.save(club);
    }
}
