package com.project.fcm.event_service.models;

import com.project.fcm.event_service.models.bases.BaseAuditableEntity;
import com.project.fcm.event_service.models.enums.EventStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = { "organizers", "images", "locations", "plan" })
@ToString(callSuper = true, exclude = { "organizers", "images", "locations", "plan" })
@Entity
@Table(name = "events")
public class Event extends BaseAuditableEntity {

    private String name;

    @Column(columnDefinition = "TEXT")
    private String introduction;

    @Column(columnDefinition = "TEXT")
    private String content;

    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    private EventStatus status;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    private Double budget;

    @Column(name = "plan_url", columnDefinition = "TEXT")
    private String planUrl;

    @Builder.Default
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<EventLocation> locations = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<EventOrganizer> organizers = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<EventImage> images = new HashSet<>();

    public void addOrganizer(EventOrganizer organizer) {
        organizers.add(organizer);
        organizer.setEvent(this);
    }

    public void addImage(EventImage image) {
        images.add(image);
        image.setEvent(this);
    }

    public void addEventRoom(EventLocation eventLocation) {
        locations.add(eventLocation);
        eventLocation.setEvent(this);
    }

}
