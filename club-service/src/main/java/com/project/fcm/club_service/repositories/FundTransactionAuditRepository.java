package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.FundTransactionAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FundTransactionAuditRepository extends JpaRepository<FundTransactionAudit, UUID> {
    Page<FundTransactionAudit> findByTransaction_Fund_ClubOrderByCreatedAtDesc(Club club, Pageable pageable);
}
