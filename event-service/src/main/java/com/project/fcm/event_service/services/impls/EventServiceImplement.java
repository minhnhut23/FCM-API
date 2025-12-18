package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.EventImage;
import com.project.fcm.event_service.models.EventLocation;
import com.project.fcm.event_service.models.Location;
import com.project.fcm.event_service.models.enums.EventStatus;
import com.project.fcm.event_service.repositories.EventRepository;
import com.project.fcm.event_service.repositories.LocationRepository;
import com.project.fcm.event_service.search.EventSearchDocument;
import com.project.fcm.event_service.search.EventSearchService;
import com.project.fcm.event_service.services.CloudinaryService;
import com.project.fcm.event_service.services.EventService;
import com.project.fcm.event_service.utils.mappers.EventMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EventServiceImplement implements EventService {

    private final EventRepository eventRepository;
    private final LocationRepository locationRepository;
    private final CloudinaryService cloudinaryService;
    private final EventSearchService searchService;

    @Override
    public Page<EventResponse> getAllEvents(Pageable pageable) {
        return eventRepository.findAllByOrderByStartDateDesc(pageable)
                .map(EventMapper::toDetailResponse);
    }

    @Override
    public Page<EventResponse> getEventsByClub(UUID clubId, Pageable pageable) {
        return eventRepository.findAllByOrganizers_ClubId(clubId, pageable)
                .map(EventMapper::toDetailResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public EventResponse getEventDetail(UUID id) {
        Event event = eventRepository.findWithDetailById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return EventMapper.toDetailResponse(event);
    }

    @Override
    @Transactional
    public EventResponse createEvent(EventCreateRequest request) {
        LocalDate today = LocalDate.now();
        validateEventTime(request);
        if (request.getOrganizerIds() == null || request.getOrganizerIds().isEmpty()) {
            throw new IllegalArgumentException("Organizers must not be empty");
        }
        List<UUID> organizerIds = EventMapper.toUuidList(request.getOrganizerIds());
        List<UUID> locationIds = EventMapper.toUuidList(request.getLocationIds());

        boolean nameExists = eventRepository.existsByNameInAnyClub(
                request.getName(),
                organizerIds,
                today);

        if (nameExists) {
            throw new IllegalArgumentException(
                    "Event name already exists in one of the selected clubs while an event is still ongoing");
        }
        Event event = EventMapper.toEntity(request);

        if (request.getPlanFile() != null && !request.getPlanFile().isEmpty()) {
            String fileUrl = cloudinaryService.uploadDocument(request.getPlanFile());
            event.setPlanUrl(fileUrl);
        }

        // Budget
        event.setBudget(request.getBudget());

        // Locations
        if (request.getLocationIds() != null && !request.getLocationIds().isEmpty()) {
            Set<EventLocation> locations = locationIds.stream()
                    .map(id -> {
                        Location loc = locationRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Location not found: " + id));
                        EventLocation el = new EventLocation();
                        el.setEvent(event);
                        el.setLocation(loc);
                        return el;
                    }).collect(Collectors.toSet());
            event.setLocations(locations);
        }

        // Images
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            Set<EventImage> images = request.getImages().stream()
                    .map(file -> {
                        String url = cloudinaryService.uploadImage(file);
                        EventImage img = new EventImage();
                        img.setEvent(event);
                        img.setImageUrl(url);
                        return img;
                    }).collect(Collectors.toSet());
            event.setImages(images);
        }

        Event saved = eventRepository.save(event);
        return EventMapper.toDetailResponse(saved);
    }

    @Transactional
    public EventResponse approveEvent(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        if (event.getStatus() == EventStatus.ACTIVE)
            throw new RuntimeException("Already approved");
        if (event.getStatus() == EventStatus.REJECTED)
            throw new RuntimeException("Cannot approve rejected");
        event.setStatus(EventStatus.ACTIVE);
        return EventMapper.toDetailResponse(eventRepository.save(event));
    }

    @Transactional
    public EventResponse rejectEvent(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        if (event.getStatus() == EventStatus.REJECTED)
            throw new RuntimeException("Already rejected");
        if (event.getStatus() == EventStatus.ACTIVE)
            throw new RuntimeException("Cannot reject approved");
        event.setStatus(EventStatus.REJECTED);
        return EventMapper.toDetailResponse(eventRepository.save(event));
    }

    @Override
    public List<EventSearchDocument> searchEvents(String keyword,
            String status,
            LocalDate fromDate,
            LocalDate toDate,
            List<UUID> organizerIds) {
        return searchService.searchAndFilter(keyword, status, fromDate, toDate, organizerIds);
    }

    private void validateEventTime(EventCreateRequest request) {
        LocalDate today = LocalDate.now();

        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new IllegalArgumentException("startDate and endDate must not be null");
        }

        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new IllegalArgumentException("startDate cannot be after endDate");
        }

        if (request.getStartDate().isBefore(today)) {
            throw new IllegalArgumentException("startDate cannot be in the past");
        }

        if (request.getStartTime() == null || request.getEndTime() == null) {
            throw new IllegalArgumentException("startTime and endTime must not be null");
        }

        if (request.getStartDate().isEqual(request.getEndDate())) {
            if (!request.getStartTime().isBefore(request.getEndTime())) {
                throw new IllegalArgumentException(
                        "For single-day events, startTime must be before endTime");
            }
        }
    }

}