package com.project.fcm.club_service.models;

import jakarta.persistence.*;
import lombok.*;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;

@Entity
@Table(name = "update_members_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UpdateMemberItem extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private UpdateMembersRequest request;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private ClubRole role;
}
