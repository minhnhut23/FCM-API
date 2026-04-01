package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.MemberRequest;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;
import com.project.fcm.club_service.models.enums.MemberRequestType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberRequestRepository extends JpaRepository<MemberRequest, UUID> {
        Page<MemberRequest> findByClubIdAndTypeInAndStatusIn(
                        UUID clubId,
                        List<MemberRequestType> types,
                        List<MemberRequestStatus> statuses,
                        Pageable pageable);

        Optional<MemberRequest> findByUserIdAndClub_IdAndTypeAndStatus(UUID userId, UUID clubId, MemberRequestType type,
                        MemberRequestStatus status);

        boolean existsByUserIdAndClub_IdAndTypeAndStatus(UUID userId, UUID clubId, MemberRequestType type,
                        MemberRequestStatus status);

        List<MemberRequest> findByUserIdAndStatus(UUID userId, MemberRequestStatus status);
}
