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
        List<Club> findByNameContainingIgnoreCase(String name);

        Optional<Club> findByNameIgnoreCase(String name);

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

        // User thường: lấy tất cả ACTIVE
        Page<Club> findByStatus(ClubStatus status, Pageable pageable);

        Page<Club> findByIdIn(List<UUID> ids, Pageable pageable);

        Page<Club> findByIdInAndStatus(List<UUID> ids, ClubStatus status, Pageable pageable);

        List<Club> findByIdInAndStatus(List<UUID> ids, ClubStatus status);
}
