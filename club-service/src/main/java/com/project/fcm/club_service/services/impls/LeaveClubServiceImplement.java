package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.LeaveClubFormRequest;
import com.project.fcm.club_service.dtos.responses.LeaveClubFormResponse;
import com.project.fcm.club_service.models.LeaveClubForm;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.enums.LeaveClubStatus;
import com.project.fcm.club_service.repositories.LeaveClubRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.services.LeaveClubService;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.LeaveClubFormMapper;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaveClubServiceImplement implements LeaveClubService {

    private final LeaveClubRepository leaveClubRepository;
    private final MemberRepository memberRepository;
    private final MemberService memberService;

    @Override
    @Transactional
    public LeaveClubFormResponse createRequestLeave(LeaveClubFormRequest request) {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User chưa đăng nhập"));

        Member member = memberRepository.findByUserIdAndClubId(currentUserId, request.getClubId())
                .orElseThrow(() -> new NoSuchElementException("Member does not belong to the specified club"));

        if (leaveClubRepository.existsByMember_IdAndMember_Club_IdAndStatus(member.getId(), request.getClubId(),
                LeaveClubStatus.PENDING)) {
            throw new IllegalStateException("You already have a pending leave request for this club");
        }

        LeaveClubForm form = new LeaveClubForm();
        form.setMember(member);
        form.setReason(request.getReason());
        form.setStatus(LeaveClubStatus.PENDING);
        form.setCreatedAt(LocalDateTime.now());

        leaveClubRepository.save(form);
        return LeaveClubFormMapper.toResponse(form);
    }

    @Override
    public Page<LeaveClubFormResponse> getAllRequestsByClubId(UUID clubId, Pageable pageable) {
        return leaveClubRepository.findByMember_Club_Id(clubId, pageable)
                .map(LeaveClubFormMapper::toResponse);
    }

    @Override
    public LeaveClubFormResponse getRequestById(UUID requestId) {
        LeaveClubForm form = leaveClubRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Leave request not found"));
        return LeaveClubFormMapper.toResponse(form);
    }

    @Override
    @Transactional
    public void cancelRequest(UUID requestId) {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));

        LeaveClubForm form = leaveClubRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Leave request not found"));

        // Check permission: only requester can cancel
        if (!form.getMember().getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only cancel your own leave request");
        }

        if (form.getStatus() != LeaveClubStatus.PENDING) {
            throw new IllegalStateException("Only pending requests can be canceled");
        }

        leaveClubRepository.delete(form);
    }

    @Override
    @Transactional
    public LeaveClubFormResponse processRequest(UUID requestId, boolean approved) {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User is not logged in"));

        LeaveClubForm form = leaveClubRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Leave request not found"));

        UUID clubId = form.getMember().getClub().getId();

        Member currentMember = memberRepository.findByUserIdAndClubId(currentUserId, clubId)
                .orElseThrow(() -> new AccessDeniedException("You are not a member of this club"));

        if (!currentMember.getClubRole().getName().equalsIgnoreCase("president")) {
            throw new AccessDeniedException("Only president can process leave requests");
        }

        if (form.getStatus() != LeaveClubStatus.PENDING) {
            throw new IllegalStateException("Request has already been processed");
        }

        form.setProcessedBy(currentUserId);

        if (approved) {
            memberService.kickMember(
                    form.getMember().getId(),
                    clubId,
                    "Approved leave request");

            form.setStatus(LeaveClubStatus.APPROVED);
        } else {
            form.setStatus(LeaveClubStatus.REJECTED);
        }

        LeaveClubForm saved = leaveClubRepository.save(form);
        return LeaveClubFormMapper.toResponse(saved);
    }

    @Override
    public boolean hasPendingRequest(UUID memberId, UUID clubId) {
        return leaveClubRepository.existsByMember_IdAndMember_Club_IdAndStatus(memberId, clubId,
                LeaveClubStatus.PENDING);
    }
}
