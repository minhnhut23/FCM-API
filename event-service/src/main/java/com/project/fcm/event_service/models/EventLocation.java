package com.project.fcm.event_service.models;

import com.project.fcm.event_service.models.bases.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@EqualsAndHashCode(callSuper = true, exclude = { "event", "location" })
@ToString(callSuper = true, exclude = { "event", "location" })
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "event_locations")
public class EventLocation extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    private String note;
}
