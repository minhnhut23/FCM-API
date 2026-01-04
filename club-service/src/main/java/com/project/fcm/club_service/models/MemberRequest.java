package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import com.project.fcm.club_service.models.enums.MemberRequestType;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@EqualsAndHashCode(callSuper = true)
@Data
@Table(name = "member_requests")
public class MemberRequest extends BaseAuditableEntity {

    @Column(nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MemberRequestType type; // JOIN | LEAVE | KICK

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MemberRequestStatus status = MemberRequestStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String reason; // chỉ LEAVE dùng

    private UUID processedBy;
}
