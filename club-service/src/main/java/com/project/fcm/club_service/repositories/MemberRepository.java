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
                  :keyword IS NULL
                  OR :keyword = ''
                  OR LOWER(m.name) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(m.code) LIKE CONCAT('%', LOWER(:keyword), '%')
                )
        ORDER BY m.clubRole.priority ASC, m.joinedDate ASC
      """)
  Page<Member> findByClubWithFilter(
      @Param("clubId") UUID clubId,
      @Param("status") MemberStatus status,
      @Param("keyword") String keyword,
      Pageable pageable);

  @Query("""
          select m.userId
          from Member m
          where m.club.id = :clubId
            and m.status = 'ACTIVE'
      """)
  List<UUID> findAllUserIdsByClubId(@Param("clubId") UUID clubId);

  boolean existsByUserIdAndClubIdAndStatus(UUID userId, UUID clubId, MemberStatus status);

  List<Member> findByClub(Club club);

  List<Member> findByUserId(UUID userId);

  List<Member> findByUserIdAndStatus(UUID userId, MemberStatus status);

  List<Member> findByUserIdAndClubRole_PriorityLessThan(UUID userId, int priority);

  Optional<Member> findByUserIdAndClubRole_Priority(UUID userId, int priority);

  List<Member> findByClub_IdAndStatusAndClubRole_PriorityLessThan(UUID clubId, MemberStatus status, int priority);

  Optional<Member> findByClubAndClubRole_Priority(Club club, int priority);

  Optional<Member> findByUserIdAndClubId(UUID userId, UUID clubId);

  Optional<Member> findByClubIdAndClubRoleId(UUID clubId, UUID clubRoleId);

  boolean existsByUserIdAndClubId(UUID userId, UUID clubId);

  boolean existsByClubAndClubRole_Priority(Club club, int priority);

  boolean existsByUserIdAndClubIdAndClubRole_Priority(UUID userId, UUID clubId, int priority);

  boolean existsByUserIdAndClubRole_Priority(UUID userId, int priority);

  boolean existsByUserIdAndClub_IdAndClubRole_PriorityLessThan(
      UUID userId,
      UUID clubId,
      int priority);
}
