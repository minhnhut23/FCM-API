package com.project.fcm.event_service.utils.mappers;

import com.project.fcm.event_service.dtos.requests.EventLocationRequest;
import com.project.fcm.event_service.dtos.requests.LocationRequest;
import com.project.fcm.event_service.dtos.responses.EventLocationResponse;
import com.project.fcm.event_service.dtos.responses.LocationResponse;
import com.project.fcm.event_service.models.EventLocation;
import com.project.fcm.event_service.models.Location;
import com.project.fcm.event_service.models.enums.AreaType;

public final class LocationMapper {

    private LocationMapper() {
    }

    public static LocationResponse toResponse(Location location) {
        if (location == null)
            return null;
        return LocationResponse.builder()
                .id(location.getId())
                .name(location.getName())
                .area(location.getArea() != null ? location.getArea().name() : null)
                .capacity(location.getCapacity())
                .build();
    }

    public static EventLocationResponse toResponse(EventLocation eventLocation) {
        if (eventLocation == null)
            return null;
        return EventLocationResponse.builder()
                .id(eventLocation.getId())
                .location(toResponse(eventLocation.getLocation()))
                .note(eventLocation.getNote())
                .date(eventLocation.getDate())
                .startTime(eventLocation.getStartTime())
                .endTime(eventLocation.getEndTime())
                .build();
    }

    public static Location toEntity(LocationRequest req) {
        if (req == null)
            return null;
        Location location = Location.builder()
                .name(req.getName())
                .area(req.getArea() != null ? AreaType.valueOf(req.getArea()) : null)
                .capacity(req.getCapacity())
                .build();
        return location;
    }

    public static void update(Location location, LocationRequest req) {
        location.setName(req.getName());
        location.setCapacity(req.getCapacity());
        location.setArea(req.getArea() != null ? AreaType.valueOf(req.getArea()) : null);
    }

    public static EventLocation toEntity(EventLocationRequest req) {
        if (req == null)
            return null;
        return EventLocation.builder()
                .note(req.getNote())
                .date(req.getDate())
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .build();
    }
}
