package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true, exclude = "studentClubs")
@ToString(callSuper = true, exclude = "studentClubs")
@Data
@NoArgsConstructor
@Entity
@Table(name = "club_roles")
public class ClubRole extends BaseEntity {

    @Column(name = "name", unique = true)
    private String name;

    @OneToMany(mappedBy = "role", fetch = FetchType.LAZY)
    private List<StudentClub> studentClubs = new ArrayList<>();
}
