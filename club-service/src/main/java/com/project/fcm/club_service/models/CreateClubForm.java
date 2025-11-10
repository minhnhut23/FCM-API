package com.project.fcm.club_service.models;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

    @Column(columnDefinition = "TEXT")
    private String purpose;

    @Column(columnDefinition = "TEXT")
    private String rule;

    @Column(columnDefinition = "TEXT")
    private String plan;

    @Column(name = "avatar_url", columnDefinition = "TEXT")
    private String avatarURL;

    @Column(name = "background_url", columnDefinition = "TEXT")
    private String backgroundURL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CreateClubStatus status;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "club_id", nullable = false, unique = true)
    private Club club;

    @Column(name = "founder_id", nullable = false, unique = true)
    private UUID founderId;

    @OneToMany(mappedBy = "createClubForm", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ClubDocument> documents = new ArrayList<>();

    @Column(name = "draft_members", columnDefinition = "TEXT")
    private String draftMembersJson;

}
