package com.project.fcm.club_service.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.fcm.club_service.models.ClubDocument;
import com.project.fcm.club_service.models.enums.DocumentType;

@Repository
public interface ClubDocumentRepository extends JpaRepository<ClubDocument, UUID> {

    List<ClubDocument> findByCreateClubFormId(UUID createClubFormId);

    List<ClubDocument> findByCreateClubFormIdAndTypeIn(UUID createClubFormId, List<DocumentType> types);
}
