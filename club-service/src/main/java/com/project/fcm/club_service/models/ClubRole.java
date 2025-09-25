package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode(callSuper = true)
@Table(name = "club_roles")
public class ClubRole extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;
}
