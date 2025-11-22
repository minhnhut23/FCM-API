package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.UpdateMembersRecord;
import com.project.fcm.club_service.models.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UpdateMembersRecordRepository extends JpaRepository<UpdateMembersRecord, UUID> {

    List<UpdateMembersRecord> findByClubIdAndStatus(UUID clubId, RequestStatus status);

    List<UpdateMembersRecord> findByClubId(UUID clubId);

    List<UpdateMembersRecord> findBySenderId(UUID senderId);
}
