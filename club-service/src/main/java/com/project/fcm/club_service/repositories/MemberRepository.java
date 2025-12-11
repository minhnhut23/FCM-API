package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.enums.MemberStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberRepository extends JpaRepository<Member, UUID>, JpaSpecificationExecutor<Member> {

  @Query("""
      SELECT m
      FROM Member m
      WHERE m.club.id = :clubId
        AND (:status IS NULL OR m.status = :status)
        AND (
              :search IS NULL
              OR CAST(:search AS string) = ''
              OR LOWER(m.name) LIKE CONCAT('%', LOWER(CAST(:search AS string)), '%')
              OR LOWER(m.code) LIKE CONCAT('%', LOWER(CAST(:search AS string)), '%')
            )
      """)
  Page<Member> findByClubWithFilter(
      @Param("clubId") UUID clubId,
      @Param("status") MemberStatus status,
      @Param("search") String search,
      Pageable pageable);

  Optional<Member> findByUserIdAndClubId(UUID userId, UUID clubId);

  boolean existsByUserIdAndClubId(UUID userId, UUID clubId);

  int countByClubId(UUID clubId);

  List<Member> findByClub(Club club);

  List<Member> findByClubId(UUID clubId);

  Optional<Member> findByClubAndClubRole_Name(Club club, String roleName);

  boolean existsByUserIdAndClubRole_NameIgnoreCase(UUID userId, String roleName);

  List<Member> findByClubIdAndClubRoleNameNot(UUID clubId, String roleName);

  List<Member> findByUserIdAndStatus(UUID userId, MemberStatus status);

  List<Member> findByUserIdAndClubRole_NameIgnoreCaseNot(UUID userId, String excludedRoleName);

  boolean existsByUserIdAndClubIdAndClubRole_NameIgnoreCase(UUID userId, UUID clubId, String roleName);

  Optional<Member> findByClubIdAndClubRoleId(UUID clubId, UUID clubRoleId);

  Optional<Member> findByClubAndNameIgnoreCase(Club club, String name);

}
