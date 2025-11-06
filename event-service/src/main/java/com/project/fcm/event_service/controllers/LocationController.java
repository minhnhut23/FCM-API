package com.project.fcm.event_service.controllers;

import com.project.fcm.event_service.dtos.requests.EventLocationRequest;
import com.project.fcm.event_service.dtos.requests.LocationRequest;
import com.project.fcm.event_service.dtos.responses.EventLocationResponse;
import com.project.fcm.event_service.dtos.responses.LocationResponse;
import com.project.fcm.event_service.services.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @PostMapping
    public LocationResponse createLocation(@RequestBody LocationRequest req) {
        return locationService.createLocation(req);
    }

    @PutMapping("/{locationId}")
    public LocationResponse updateLocation(@PathVariable UUID locationId,
            @RequestBody LocationRequest req) {
        return locationService.updateLocation(locationId, req);
    }

    @GetMapping
    public List<LocationResponse> getAllLocations() {
        return locationService.getAllLocations();
    }

    @PostMapping("/event/{eventId}")
    public EventLocationResponse addLocationToEvent(@PathVariable UUID eventId,
            @RequestBody EventLocationRequest req) {
        return locationService.addLocationToEvent(eventId, req);
    }

    @GetMapping("/event/{eventId}")
    public List<EventLocationResponse> getEventLocations(@PathVariable UUID eventId) {
        return locationService.getEventLocations(eventId);
    }
}
