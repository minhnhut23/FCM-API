package com.project.fcm.club_service.models;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;
import java.util.UUID;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;

@Entity
@Table(name = "update_members_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UpdateMembersRequest extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;

    @Column(nullable = false)
    private UUID senderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MemberRequestStatus status; // PENDING, APPROVED, REJECTED

    @Column(name = "reject_reason")
    private String rejectReason;
    private String signatureUrl;
    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UpdateMemberItem> items;
}
