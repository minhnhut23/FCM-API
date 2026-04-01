package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubFund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClubFundRepository extends JpaRepository<ClubFund, UUID> {
    Optional<ClubFund> findByClub(Club club);

}
