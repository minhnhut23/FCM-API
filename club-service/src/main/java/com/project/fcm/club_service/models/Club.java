package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import com.project.fcm.club_service.models.enums.ClubStatus;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true, exclude = "members")
@ToString(callSuper = true, exclude = "members")
@Data
@NoArgsConstructor
@Entity
@Table(name = "clubs")
public class Club extends BaseAuditableEntity {

    private String name;

    @Column(columnDefinition = "TEXT")
    private String introduction;

    @Column(columnDefinition = "TEXT")
    private String rule;

    @Enumerated(EnumType.STRING)
    private ClubStatus status;

    private int numberOfMember;

    @Column(columnDefinition = "TEXT")
    private String plan;

    @Column(columnDefinition = "TEXT")
    private String avatarURL;

    @Column(columnDefinition = "TEXT")
    private String backgroundURL;

    @OneToMany(mappedBy = "club", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Member> members = new ArrayList<>();

}
