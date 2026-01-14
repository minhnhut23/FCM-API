package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.UpdateMembersRequest;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UpdateMembersRequestRepository extends JpaRepository<UpdateMembersRequest, UUID> {

        Page<UpdateMembersRequest> findByStatus(
                        MemberRequestStatus status,
                        Pageable pageable);

        Page<UpdateMembersRequest> findByClub_Id(
                        UUID clubId,
                        Pageable pageable);

        Page<UpdateMembersRequest> findByClub_IdAndStatus(
                        UUID clubId,
                        MemberRequestStatus status,
                        Pageable pageable);

        boolean existsByClub_IdAndStatus(UUID clubId, MemberRequestStatus status);
}
