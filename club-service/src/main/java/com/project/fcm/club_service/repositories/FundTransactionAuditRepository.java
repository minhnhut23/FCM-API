package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.FundTransactionAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FundTransactionAuditRepository extends JpaRepository<FundTransactionAudit, UUID> {
}
