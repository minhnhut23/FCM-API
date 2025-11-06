package com.project.fcm.event_service.services;

import com.project.fcm.event_service.dtos.requests.EventLocationRequest;
import com.project.fcm.event_service.dtos.requests.LocationRequest;
import com.project.fcm.event_service.dtos.responses.EventLocationResponse;
import com.project.fcm.event_service.dtos.responses.LocationResponse;

import java.util.List;
import java.util.UUID;

public interface LocationService {

    LocationResponse createLocation(LocationRequest request);

    LocationResponse updateLocation(UUID locationId, LocationRequest request);

    List<LocationResponse> getAllLocations();

    EventLocationResponse addLocationToEvent(UUID eventId, EventLocationRequest request);

    List<EventLocationResponse> getEventLocations(UUID eventId);
}
