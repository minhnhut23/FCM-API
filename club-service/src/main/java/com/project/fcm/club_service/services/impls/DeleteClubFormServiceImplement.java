package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.DeleteClubRequest;
import com.project.fcm.club_service.dtos.responses.DeleteClubResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.DeleteClubForm;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.enums.DeleteClubStatus;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.DeleteClubFormRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.services.DeleteClubFormService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeleteClubFormServiceImplement implements DeleteClubFormService {

        private final DeleteClubFormRepository deleteClubFormRepository;
        private final ClubRepository clubRepository;
        private final MemberRepository memberRepository;

        @Override
        @Transactional
        public DeleteClubResponse createDeleteRequest(UUID requesterId, DeleteClubRequest request) {
                Club club = clubRepository.findById(request.getClubId())
                                .orElseThrow(() -> new RuntimeException("Club not found"));

                Member requester = memberRepository.findByUserIdAndClubId(requesterId, club.getId())
                                .orElseThrow(() -> new RuntimeException("Requester is not a member of this club"));

                if (!"Founder".equalsIgnoreCase(requester.getClubRole().getName())) {
                        throw new RuntimeException("Only founder can request club deletion");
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
                // business logic: có thể set Club thành DELETED hoặc xoá thật trong DB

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
                                .requesterName(form.getRequester().getUser().getName())
                                .status(form.getStatus())
                                .reason(form.getReason())
                                .createdAt(form.getCreatedAt())
                                .build();
        }
}
