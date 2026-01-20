package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@EqualsAndHashCode(callSuper = true)
@Table(name = "fund_semester_member_status")
public class FundSemesterMemberStatus extends BaseAuditableEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false)
    private String semester;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false)
    private Boolean requested = false;

    @Column(nullable = false)
    private Boolean confirmed = false;

    private BigDecimal amount;
}
