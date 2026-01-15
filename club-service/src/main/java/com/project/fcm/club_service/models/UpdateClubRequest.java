package com.project.fcm.club_service.models;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import com.project.fcm.club_service.models.enums.RequestClubStatus;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString(exclude = "club")
@EqualsAndHashCode(exclude = "club")
@Entity
@Table(name = "update_club_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateClubRequest extends BaseAuditableEntity {

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;

    @Column(nullable = false)
    private UUID senderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestClubStatus status;

    private String name;
    private String introduction;
    private String rule;
    private String avatarUrl;
    private String backgroundUrl;
    private String signatureUrl;

    @Column(columnDefinition = "TEXT")
    private String rejectReason;
}
