package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.TreasurerBankInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TreasurerBankInfoRepository extends JpaRepository<TreasurerBankInfo, UUID> {
    Optional<TreasurerBankInfo> findByTreasurer(Member treasurer);

    Optional<TreasurerBankInfo> findByTreasurer_Club(Club club);
}
