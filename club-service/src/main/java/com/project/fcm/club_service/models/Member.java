package com.project.fcm.club_service.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import com.project.fcm.club_service.models.enums.MemberStatus;

import jakarta.persistence.*;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@Entity
@Table(name = "members")
public class Member extends BaseAuditableEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_role_id", nullable = false)
    private ClubRole clubRole;

    @Enumerated(EnumType.STRING)
    private MemberStatus status;

    @Column(name = "name")
    private String name;

    @Column(name = "code")
    private String code;

    @OneToOne(mappedBy = "treasurer", fetch = FetchType.LAZY)
    private TreasurerBankInfo bankInfo;

    @OneToMany(mappedBy = "member", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FundSemesterMemberStatus> fundStatus = new ArrayList<>();

    @Column(name = "joined_date")
    private LocalDateTime joinedDate;

    @Column(name = "left_date")
    private LocalDateTime leftDate;

}