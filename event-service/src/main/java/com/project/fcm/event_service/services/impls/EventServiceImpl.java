package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.EventImage;
import com.project.fcm.event_service.models.EventLocation;
import com.project.fcm.event_service.models.EventOrganizer;
import com.project.fcm.event_service.models.Location;
import com.project.fcm.event_service.models.enums.EventStatus;
import com.project.fcm.event_service.models.enums.OrganizerStatus;
import com.project.fcm.event_service.models.enums.OrganizerType;
import com.project.fcm.event_service.repositories.EventRepository;
import com.project.fcm.event_service.repositories.LocationRepository;
import com.project.fcm.event_service.services.EventService;
import com.project.fcm.event_service.utils.mappers.EventMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final LocationRepository locationRepository;

    @Override
    public Page<EventResponse> getAllEvents(Pageable pageable) {
        Page<Event> page = eventRepository.findAllByOrderByStartDateDesc(pageable);
        return page.map(EventMapper::toResponse);
    }

    @Override
    public Page<EventResponse> getEventsByClub(UUID clubId, Pageable pageable) {
        Page<Event> page = eventRepository.findAllByOrganizers_ClubId(clubId, pageable);
        return page.map(EventMapper::toDetailResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public EventResponse getEventDetail(UUID id) {
        Event event = eventRepository.findWithDetailById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        return EventMapper.toDetailResponse(event);
    }

    @Transactional
    @Override
    public EventResponse createEvent(EventCreateRequest request) {
        Event event = EventMapper.toEntity(request);

        // Locations
        if (request.getLocationIds() != null && !request.getLocationIds().isEmpty()) {
            Set<EventLocation> locations = request.getLocationIds().stream()
                    .map(id -> {
                        Location loc = locationRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Location not found: " + id));
                        EventLocation el = new EventLocation();
                        el.setEvent(event);
                        el.setLocation(loc);
                        return el;
                    })
                    .collect(Collectors.toSet());
            event.setLocations(locations);
        }

        // Organizers
        if (request.getOrganizerIds() != null && !request.getOrganizerIds().isEmpty()) {
            Set<EventOrganizer> organizers = request.getOrganizerIds().stream()
                    .map(clubId -> {
                        EventOrganizer org = new EventOrganizer();
                        org.setEvent(event);
                        org.setClubId(clubId);
                        org.setOrganizerType(OrganizerType.MAIN); // bắt buộc
                        org.setStatus(OrganizerStatus.INVITED); // mặc định
                        return org;
                    })
                    .collect(Collectors.toSet());
            event.setOrganizers(organizers);
        }

        // Images
        if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
            Set<EventImage> images = request.getImageUrls().stream()
                    .map(url -> {
                        EventImage img = new EventImage();
                        img.setEvent(event);
                        img.setImageUrl(url);
                        return img;
                    })
                    .collect(Collectors.toSet());
            event.setImages(images);
        }

        Event savedEvent = eventRepository.save(event);

        return EventMapper.toDetailResponse(savedEvent);
    }

    @Transactional
    public EventResponse approveEvent(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event.getStatus() == EventStatus.ACTIVE) {
            throw new RuntimeException("Event is already approved");
        }
        if (event.getStatus() == EventStatus.REJECTED) {
            throw new RuntimeException("Rejected event cannot be approved");
        }

        event.setStatus(EventStatus.ACTIVE);
        return EventMapper.toDetailResponse(eventRepository.save(event));
    }

    @Transactional
    public EventResponse rejectEvent(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event.getStatus() == EventStatus.REJECTED) {
            throw new RuntimeException("Event is already rejected");
        }
        if (event.getStatus() == EventStatus.ACTIVE) {
            throw new RuntimeException("Approved event cannot be rejected");
        }

        event.setStatus(EventStatus.REJECTED);
        return EventMapper.toDetailResponse(eventRepository.save(event));
    }

}
