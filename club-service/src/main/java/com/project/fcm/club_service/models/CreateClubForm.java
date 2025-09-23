package com.project.fcm.club_service.models;

import java.util.ArrayList;
import java.util.List;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import com.project.fcm.club_service.models.enums.CreateClubStatus;
import jakarta.persistence.*;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "create_club_forms")
public class CreateClubForm extends BaseAuditableEntity {

    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String introduction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CreateClubStatus status;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "founder_id", nullable = false, unique = true)
    private User founder;

    @OneToMany(mappedBy = "clubForm", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<FileAttachment> fileAttachments = new ArrayList<>();

}
