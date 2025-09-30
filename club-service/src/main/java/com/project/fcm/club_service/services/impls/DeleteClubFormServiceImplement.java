package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.DeleteClubRequest;
import com.project.fcm.club_service.dtos.responses.DeleteClubResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.DeleteClubForm;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.enums.DeleteClubStatus;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.DeleteClubRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.services.DeleteClubFormService;
import com.project.fcm.club_service.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeleteClubFormServiceImplement implements DeleteClubFormService {

        private final DeleteClubRepository deleteClubFormRepository;
        private final ClubRepository clubRepository;
        private final MemberRepository memberRepository;

        @Override
        @Transactional
        public DeleteClubResponse createDeleteRequest(DeleteClubRequest request) {
                UUID currentUserId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User chưa đăng nhập"));

                Club club = clubRepository.findById(request.getClubId())
                                .orElseThrow(() -> new RuntimeException("Club not found"));

                Member requester = memberRepository.findByUserIdAndClubId(currentUserId, club.getId())
                                .orElseThrow(() -> new RuntimeException("Requester is not a member of this club"));

                if (!"President".equalsIgnoreCase(requester.getClubRole().getName())) {
                        throw new RuntimeException("Only president can request club deletion");
                }

                DeleteClubForm saved = deleteClubFormRepository.save(DeleteClubForm.builder()
                                .club(club)
                                .requester(requester)
                                .status(DeleteClubStatus.PENDING)
                                .reason(request.getReason())
                                .build());

                return toResponse(saved);
        }

        @Override
        public List<DeleteClubResponse> getAllRequests() {
                return deleteClubFormRepository.findAll()
                                .stream()
                                .map(this::toResponse)
                                .collect(Collectors.toList());
        }

        @Override
        @Transactional
        public DeleteClubResponse approveRequest(UUID requestId) {
                DeleteClubForm form = deleteClubFormRepository.findById(requestId)
                                .orElseThrow(() -> new RuntimeException("Delete request not found"));

                form.setStatus(DeleteClubStatus.APPROVED);
                // TODO: thêm business logic: set Club thành DELETED hoặc xóa thật trong DB

                return toResponse(deleteClubFormRepository.save(form));
        }

        @Override
        @Transactional
        public DeleteClubResponse rejectRequest(UUID requestId, String reason) {
                DeleteClubForm form = deleteClubFormRepository.findById(requestId)
                                .orElseThrow(() -> new RuntimeException("Delete request not found"));

                form.setStatus(DeleteClubStatus.REJECTED);
                form.setReason(reason);

                return toResponse(deleteClubFormRepository.save(form));
        }

        private DeleteClubResponse toResponse(DeleteClubForm form) {
                return DeleteClubResponse.builder()
                                .id(form.getId())
                                .clubId(form.getClub().getId())
                                .clubName(form.getClub().getName())
                                .requesterId(form.getRequester().getId())
                                .status(form.getStatus().name())
                                .reason(form.getReason())
                                .createdAt(form.getCreatedAt())
                                .build();
        }

}
