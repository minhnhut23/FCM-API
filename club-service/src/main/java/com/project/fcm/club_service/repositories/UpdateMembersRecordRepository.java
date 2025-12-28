package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.UpdateMembersRequest;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UpdateMembersRecordRepository extends JpaRepository<UpdateMembersRequest, UUID> {

    List<UpdateMembersRequest> findByClubIdAndStatus(UUID clubId, MemberRequestStatus status);

    List<UpdateMembersRequest> findByClubId(UUID clubId);

    List<UpdateMembersRequest> findBySenderId(UUID senderId);
}
