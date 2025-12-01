package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;

import java.util.List;

import jakarta.persistence.*;
import lombok.*;
import lombok.Builder;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@EqualsAndHashCode(callSuper = true)
@Table(name = "club_roles")
public class ClubRole extends BaseAuditableEntity {

    @Column(nullable = false, unique = true)
    private String name;

    @OneToMany(mappedBy = "role", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UpdateMemberItem> updateMemberItems;

    public ClubRole(String name) {
        this.name = name;
    }
}
