package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true, exclude = "members")
@ToString(callSuper = true, exclude = "members")
@Data
@NoArgsConstructor
@Entity
@Table(name = "club_roles")
public class ClubRole extends BaseEntity {

    public ClubRole(String name) {
        this.name = name;
    }

    @Column(name = "name", unique = true)
    private String name;

    @OneToMany(mappedBy = "clubRole", fetch = FetchType.LAZY)
    private List<Member> members = new ArrayList<>();
}
