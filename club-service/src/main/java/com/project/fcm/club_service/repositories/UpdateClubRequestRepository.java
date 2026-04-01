package com.project.fcm.club_service.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.fcm.club_service.models.UpdateClubRequest;
import com.project.fcm.club_service.models.enums.RequestClubStatus;

public interface UpdateClubRequestRepository
        extends JpaRepository<UpdateClubRequest, UUID> {

    // Check tồn tại request PENDING cho club
    boolean existsByClub_IdAndStatus(UUID clubId, RequestClubStatus status);

    Page<UpdateClubRequest> findByStatus(
            RequestClubStatus status,
            Pageable pageable);

    // President xem request theo club
    List<UpdateClubRequest> findByClub_Id(UUID clubId);

    // Admin xem tất cả (paging)
    Page<UpdateClubRequest> findAll(Pageable pageable);
}
