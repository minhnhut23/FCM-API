package com.project.fcm.event_service.models;

import com.project.fcm.event_service.models.bases.BaseAuditableEntity;
import com.project.fcm.event_service.models.enums.AreaType;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true, exclude = "eventLocations")
@ToString(callSuper = true, exclude = "eventLocations")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "locations")
public class Location extends BaseAuditableEntity {

    private String name;
    private Integer capacity;
    private String description;

    @Enumerated(EnumType.STRING)
    private AreaType area;

    @Builder.Default
    @OneToMany(mappedBy = "location", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EventLocation> eventLocations = new ArrayList<>();

    public void addEventRoom(EventLocation eventLocation) {
        eventLocations.add(eventLocation);
        eventLocation.setLocation(this);
    }
}
