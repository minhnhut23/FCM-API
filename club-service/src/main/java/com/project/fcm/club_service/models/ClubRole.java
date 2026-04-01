package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@EqualsAndHashCode(callSuper = true)
@Table(name = "club_roles")
public class ClubRole extends BaseAuditableEntity {

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id")
    private Club club;

    /**
     * Số càng nhỏ quyền càng cao
     * 0: President
     * 1: Vice President
     * 2: Treasurer
     * 3: Department Head / Officer
     * 4: Member
     */
    @Column(nullable = false)
    private int priority;

}
