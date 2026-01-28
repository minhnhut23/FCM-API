//package com.project.fcm.identity_service.repositories;
//
//import com.project.fcm.identity_service.models.UserBanRecord;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.time.LocalDateTime;
//import java.util.Optional;
//import java.util.UUID;
//import java.util.List;
//
//public interface UserBanRecordRepository extends JpaRepository<UserBanRecord, UUID> {
//    List<UserBanRecord> findByUserIdOrderByCreatedAtDesc(UUID userId);
//    boolean existsByUserIdAndBannedUntilAfter(UUID userId, LocalDateTime now);
//    Optional<UserBanRecord> findFirstByUserIdAndBannedUntilAfterOrderByBannedUntilDesc(UUID userId, LocalDateTime now);
//
//}
