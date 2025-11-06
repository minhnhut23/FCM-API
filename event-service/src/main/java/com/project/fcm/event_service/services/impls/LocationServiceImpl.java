package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.dtos.requests.EventLocationRequest;
import com.project.fcm.event_service.dtos.requests.LocationRequest;
import com.project.fcm.event_service.dtos.responses.EventLocationResponse;
import com.project.fcm.event_service.dtos.responses.LocationResponse;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.EventLocation;
import com.project.fcm.event_service.models.Location;
import com.project.fcm.event_service.repositories.EventLocationRepository;
import com.project.fcm.event_service.repositories.EventRepository;
import com.project.fcm.event_service.repositories.LocationRepository;
import com.project.fcm.event_service.services.LocationService;
import com.project.fcm.event_service.utils.mappers.LocationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;
    private final EventRepository eventRepository;
    private final EventLocationRepository eventLocationRepository;

    @Override
    @Transactional
    public LocationResponse createLocation(LocationRequest request) {
        Location location = LocationMapper.toEntity(request);
        Location saved = locationRepository.save(location);
        return LocationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public LocationResponse updateLocation(UUID locationId, LocationRequest request) {
        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Location not found"));
        LocationMapper.update(location, request);
        Location updated = locationRepository.save(location);
        return LocationMapper.toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocationResponse> getAllLocations() {
        return locationRepository.findAll()
                .stream()
                .map(LocationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EventLocationResponse addLocationToEvent(UUID eventId, EventLocationRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        Location location = locationRepository.findById(request.getLocationId())
                .orElseThrow(() -> new RuntimeException("Location not found"));

        EventLocation eventLocation = LocationMapper.toEntity(request);
        eventLocation.setEvent(event);
        eventLocation.setLocation(location);

        EventLocation saved = eventLocationRepository.save(eventLocation);
        return LocationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventLocationResponse> getEventLocations(UUID eventId) {
        return eventLocationRepository.findByEventId(eventId)
                .stream()
                .map(LocationMapper::toResponse)
                .collect(Collectors.toList());
    }
}
