package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.FundTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FundTransactionRepository extends JpaRepository<FundTransaction, UUID> {
}
