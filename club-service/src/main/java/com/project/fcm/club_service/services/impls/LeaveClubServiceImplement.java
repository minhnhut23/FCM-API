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
import com.project.fcm.club_service.repositories.LeaveClubFormRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.repositories.UserRepository;
import com.project.fcm.club_service.services.LeaveClubService;
import com.project.fcm.club_service.utils.mappers.LeaveClubFormMapper;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaveClubServiceImplement implements LeaveClubService {

    private final LeaveClubFormRepository leaveClubRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public LeaveClubFormResponse createRequestLeave(UUID clubId, LeaveClubFormRequest request, UUID currentUserId) {
        try {
            Member studentClub = memberRepository.findById(request.getStudentClubId())
                    .orElseThrow(() -> new NoSuchElementException("StudentClub not found"));

            if (!studentClub.getClub().getId().equals(clubId)) {
                throw new IllegalArgumentException("StudentClub does not belong to the specified club");
            }

            if (!studentClub.getUser().getId().equals(currentUserId)) {
                throw new AccessDeniedException("You cannot submit a request on behalf of others.");
            }

            LeaveClubForm form = new LeaveClubForm();
            form.setStudentClub(studentClub);
            form.setReason(request.getReason());
            form.setStatus(LeaveClubStatus.PENDING);
            form.setCreatedAt(LocalDateTime.now());

            leaveClubRepository.save(form);
            return LeaveClubFormMapper.toResponse(form);
        } catch (NoSuchElementException | AccessDeniedException | IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RuntimeException("Unexpected error while creating leave request", ex);
        }
    }

    @Override
    public Page<LeaveClubFormResponse> getAllRequestsByClubId(UUID clubId, Pageable pageable) {
        try {
            return leaveClubRepository.findByStudentClub_Club_Id(clubId, pageable)
                    .map(LeaveClubFormMapper::toResponse);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch leave requests: " + e.getMessage(), e);
        }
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
        try {
            LeaveClubForm form = leaveClubRepository.findById(requestId)
                    .orElseThrow(() -> new NoSuchElementException("Leave request not found"));

            if (form.getStatus() != LeaveClubStatus.PENDING) {
                throw new IllegalStateException("Only pending requests can be canceled.");
            }

            leaveClubRepository.delete(form);

        } catch (Exception e) {
            throw new RuntimeException("Failed to cancel request: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public LeaveClubFormResponse processRequest(UUID requestId, boolean approved, UUID updatedById) {
        try {
            LeaveClubForm form = leaveClubRepository.findById(requestId)
                    .orElseThrow(() -> new NoSuchElementException("Leave request not found"));

            if (form.getStatus() != LeaveClubStatus.PENDING) {
                throw new IllegalStateException("Request already processed.");
            }

            if (updatedById != null) {
                boolean exists = userRepository.existsById(updatedById);
                if (!exists) {
                    throw new NoSuchElementException("Updater user not found");
                }
                form.setUpdatedBy(updatedById);
            }

            LeaveClubStatus newStatus = approved ? LeaveClubStatus.APPROVED : LeaveClubStatus.REJECTED;
            form.setStatus(newStatus);

            LeaveClubForm savedForm = leaveClubRepository.save(form);
            return LeaveClubFormMapper.toResponse(savedForm);

        } catch (Exception e) {
            throw new RuntimeException("Failed to process request: " + e.getMessage(), e);
        }
    }
}
