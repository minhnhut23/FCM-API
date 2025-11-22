package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.UpdateMemberItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UpdateMemberItemRepository extends JpaRepository<UpdateMemberItem, UUID> {

    List<UpdateMemberItem> findByRequestId(UUID requestId);

    List<UpdateMemberItem> findByMemberId(UUID memberId);
}
