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
@Table(name = "club_semester_notification")
public class ClubSemesterNotification extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fund_id")
    private ClubFund clubFund;

    @Column(nullable = false)
    private String semester; // "1-4", "5-8", "9-12"

    @Column(nullable = false)
    private int year;
}
