package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.UpdateMembersItemDTO;
import com.project.fcm.club_service.dtos.requests.UpdateMembersRequestDTO;
import com.project.fcm.club_service.dtos.responses.UpdateMembersResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.UpdateMemberItem;
import com.project.fcm.club_service.models.UpdateMembersRequest;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;
import com.project.fcm.club_service.repositories.UpdateMembersRequestRepository;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.services.UpdateMembersService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.UpdateMembersMapper;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UpdateMembersServiceImpl implements UpdateMembersService {

    private final UpdateMembersRequestRepository updateMembersRequestRepository;
    private final MemberRepository memberRepository;
    private final ClubRepository clubRepository;
    private final ClubRoleRepository clubRoleRepository;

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
    public UpdateMembersResponse createRequest(UUID clubId, UpdateMembersRequestDTO requestForm) {

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new IllegalArgumentException("Club not found"));

        boolean hasPending = updateMembersRequestRepository
                .existsByClub_IdAndStatus(clubId, MemberRequestStatus.PENDING);

        if (hasPending) {
            throw new IllegalStateException(
                    "There is already a pending update members request for this club");
        }

        UpdateMembersRequest request = UpdateMembersRequest.builder()
                .club(club)
                .status(MemberRequestStatus.PENDING)
                .build();

        List<UpdateMemberItem> items = new ArrayList<>();

        for (UpdateMembersItemDTO dto : requestForm.getMembers()) {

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

            items.add(UpdateMemberItem.builder()
                    .request(request)
                    .role(role)
                    .oldMember(oldMember)
                    .newMember(newMember)
                    .build());
        }

        request.setItems(items);
        updateMembersRequestRepository.save(request);

        return UpdateMembersMapper.toResponse(request);
    }

    @Override
    @Transactional
    public UpdateMembersResponse updateRequest(UUID requestId, UpdateMembersRequestDTO form) {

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

        request.getItems().clear();

        for (UpdateMembersItemDTO dto : form.getMembers()) {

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

        updateMembersRequestRepository.save(request);

        return UpdateMembersMapper.toResponse(request);
    }

    @Override
    @Transactional
    public UpdateMembersResponse approve(UUID requestId) {

        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can approve update members request");
        }
        UpdateMembersRequest request = updateMembersRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        if (request.getStatus() != MemberRequestStatus.PENDING) {
            throw new IllegalStateException("Request already processed");
        }

        for (UpdateMemberItem item : request.getItems()) {

            ClubRole role = item.getRole();
            Member oldMember = item.getOldMember();
            Member newMember = item.getNewMember();

            if (oldMember != null) {
                ClubRole memberRole = clubRoleRepository
                        .findByClubAndPriority(request.getClub(), 4)
                        .orElseThrow(() -> new IllegalStateException("MEMBER role not found"));

                oldMember.setClubRole(memberRole);
                memberRepository.save(oldMember);
            }

            if (newMember != null) {
                newMember.setClubRole(role);
                memberRepository.save(newMember);
            }
        }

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

}