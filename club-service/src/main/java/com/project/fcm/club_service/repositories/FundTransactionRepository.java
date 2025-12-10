package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubFund;
import com.project.fcm.club_service.models.FundTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface FundTransactionRepository extends JpaRepository<FundTransaction, UUID> {
    List<FundTransaction> findByFundOrderByCreatedAtDesc(ClubFund fund);
    Page<FundTransaction> findByFundAndIsDeletedFalse(ClubFund fund, Pageable pageable);
    Boolean existsByContentAndFund_Club(String content, Club club);
}
