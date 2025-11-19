package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.FundSemesterMemberStatus;
import com.project.fcm.club_service.models.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface FundSemesterMemberStatusRepository extends JpaRepository<FundSemesterMemberStatus, UUID> {
    List<FundSemesterMemberStatus> findByClubAndSemesterAndYear(Club club, String semester, int year);

    Optional<FundSemesterMemberStatus> findByClubAndMemberAndSemesterAndYear(Club club, Member member, String semester, int year);

}
