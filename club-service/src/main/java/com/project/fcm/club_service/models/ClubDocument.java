package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import com.project.fcm.club_service.models.enums.DocumentType;

import jakarta.persistence.*;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "club")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "club_documents")
public class ClubDocument extends BaseAuditableEntity {

    @Column(columnDefinition = "TEXT")
    private String fileURL;

    private String fileName;

    private String fileType;

    @Enumerated(EnumType.STRING)
    private DocumentType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "create_club_form_id")
    private CreateClubForm createClubForm;

}
