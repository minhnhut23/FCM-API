package com.project.fcm.event_service.models;

import com.project.fcm.event_service.models.bases.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = "event") // <- loại trừ event
@ToString(callSuper = true, exclude = "event") // <- tránh infinite recursion khi in log
@Entity
@Table(name = "event_plans")
public class EventPlan extends BaseAuditableEntity {

    @Column(columnDefinition = "TEXT")
    private String plan;

    @Column(columnDefinition = "TEXT")
    private String reason;

    private Double budget;

    @Column(name = "file_url", columnDefinition = "TEXT")
    private String fileUrl;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false, unique = true)
    private Event event;
}
