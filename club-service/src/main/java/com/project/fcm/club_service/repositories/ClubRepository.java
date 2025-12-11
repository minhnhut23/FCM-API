package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.enums.ClubStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClubRepository extends JpaRepository<Club, UUID>, JpaSpecificationExecutor<Club> {

        Boolean existsByNameIgnoreCase(String name);

        boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

        Page<Club> findByNameContainingIgnoreCaseOrIntroductionContainingIgnoreCase(
                        String nameKeyword,
                        String introKeyword,
                        Pageable pageable);

        @Query("""
                        SELECT c
                        FROM Club c
                        WHERE c.status IN :statuses
                          AND (
                              LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(c.introduction) LIKE LOWER(CONCAT('%', :keyword, '%'))
                          )
                        """)
        Page<Club> searchByKeywordForStatuses(
                        @Param("statuses") List<ClubStatus> statuses,
                        @Param("keyword") String keyword,
                        Pageable pageable);

        Page<Club> findByStatusIn(List<ClubStatus> statuses, Pageable pageable);

        List<Club> findByIdIn(List<UUID> ids);

        List<Club> findByIdInAndStatusIn(List<UUID> ids, List<ClubStatus> statuses);

        Optional<Club> findByName(String name);

}
