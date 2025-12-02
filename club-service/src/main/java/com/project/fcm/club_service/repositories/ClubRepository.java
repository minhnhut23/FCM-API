package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.enums.ClubStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClubRepository extends JpaRepository<Club, UUID>, JpaSpecificationExecutor<Club> {

        // ================= Basic find =================

        Boolean existsByNameIgnoreCase(String name);

        boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

        // ================= Paging & search =================

        // Admin: tìm theo keyword, không giới hạn status
        Page<Club> findByNameContainingIgnoreCaseOrIntroductionContainingIgnoreCase(
                        String nameKeyword,
                        String introKeyword,
                        Pageable pageable);

        // User thường: tìm theo keyword, chỉ hiển thị ACTIVE
        Page<Club> findByStatusAndNameContainingIgnoreCaseOrStatusAndIntroductionContainingIgnoreCase(
                        ClubStatus status1, String nameKeyword,
                        ClubStatus status2, String introKeyword,
                        Pageable pageable);

        Page<Club> findByStatusIn(List<ClubStatus> statuses, Pageable pageable);

        Page<Club> findByIdIn(List<UUID> ids, Pageable pageable);

        Page<Club> findByIdInAndStatusIn(List<UUID> ids, List<ClubStatus> statuses, Pageable pageable);

        List<Club> findByIdIn(List<UUID> ids);

        List<Club> findByIdInAndStatusIn(List<UUID> ids, List<ClubStatus> statuses);

        Optional<Club> findByName(String name);

}
