package com.project.fcm.club_service.models;

import java.util.UUID;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import com.project.fcm.club_service.models.enums.RequestClubStatus;
import jakarta.persistence.*;
import lombok.*;
import net.minidev.json.annotate.JsonIgnore;

@ToString(exclude = "club")
@EqualsAndHashCode(exclude = "club", callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "create_club_forms")
public class CreateClubForm extends BaseAuditableEntity {

    @Column(nullable = false)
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

    @Column(name = "signature_url", columnDefinition = "TEXT")
    private String signatureURL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestClubStatus status;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id", nullable = true)
    private Club club;

    @Column(name = "founder_id", nullable = false)
    private UUID founderId;

    @Column(name = "draft_members", columnDefinition = "TEXT")
    private String draftMembersJson;

    @Column(columnDefinition = "TEXT")
    private String reason;
}
