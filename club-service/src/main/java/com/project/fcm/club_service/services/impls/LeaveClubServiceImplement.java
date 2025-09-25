package com.project.fcm.club_service.services.impls;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.project.fcm.club_service.dtos.requests.LeaveClubFormRequest;
import com.project.fcm.club_service.dtos.responses.LeaveClubFormResponse;
import com.project.fcm.club_service.models.LeaveClubForm;
import com.project.fcm.club_service.models.enums.LeaveClubStatus;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.repositories.LeaveClubRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.services.LeaveClubService;
import com.project.fcm.club_service.utils.mappers.LeaveClubFormMapper;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaveClubServiceImplement implements LeaveClubService {

    private final LeaveClubRepository leaveClubRepository;
    private final MemberRepository memberRepository;

    @Override
    @Transactional
    public LeaveClubFormResponse createRequestLeave(UUID clubId, LeaveClubFormRequest request, UUID currentUserId) {
        Member member = memberRepository.findById(request.getStudentClubId())
                .orElseThrow(() -> new NoSuchElementException("Member not found"));

        if (!member.getClub().getId().equals(clubId)) {
            throw new IllegalArgumentException("Member does not belong to the specified club");
        }

        if (!member.getUserId().equals(currentUserId)) { // check bằng userId
            throw new AccessDeniedException("You cannot submit a request on behalf of others.");
        }

        LeaveClubForm form = new LeaveClubForm();
        form.setStudentClub(member);
        form.setReason(request.getReason());
        form.setStatus(LeaveClubStatus.PENDING);
        form.setCreatedAt(LocalDateTime.now());

        leaveClubRepository.save(form);
        return LeaveClubFormMapper.toResponse(form);
    }

    @Override
    public Page<LeaveClubFormResponse> getAllRequestsByClubId(UUID clubId, Pageable pageable) {
        return leaveClubRepository.findByStudentClub_Club_Id(clubId, pageable)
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
        LeaveClubForm form = leaveClubRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Leave request not found"));

        if (form.getStatus() != LeaveClubStatus.PENDING) {
            throw new IllegalStateException("Only pending requests can be canceled.");
        }

        leaveClubRepository.delete(form);
    }

    @Override
    @Transactional
    public LeaveClubFormResponse processRequest(UUID requestId, boolean approved, UUID updatedById) {
        LeaveClubForm form = leaveClubRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Leave request not found"));

        if (form.getStatus() != LeaveClubStatus.PENDING) {
            throw new IllegalStateException("Request already processed.");
        }

        form.setUpdatedBy(updatedById); // chỉ set UUID thôi, không check user service

        LeaveClubStatus newStatus = approved ? LeaveClubStatus.APPROVED : LeaveClubStatus.REJECTED;
        form.setStatus(newStatus);

        LeaveClubForm savedForm = leaveClubRepository.save(form);
        return LeaveClubFormMapper.toResponse(savedForm);
    }
}
