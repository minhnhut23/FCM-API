package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.clients.ClubClient;
import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.messages.NotificationSender;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.EventImage;
import com.project.fcm.event_service.models.EventOrganizer;
import com.project.fcm.event_service.models.enums.EventStatus;
import com.project.fcm.event_service.models.enums.OrganizerStatus;
import com.project.fcm.event_service.repositories.EventRepository;
import com.project.fcm.event_service.search.EventSearchService;
import com.project.fcm.event_service.services.CloudinaryService;
import com.project.fcm.event_service.services.EventService;
import com.project.fcm.event_service.utils.SecurityUtil;
import com.project.fcm.event_service.utils.mappers.EventMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EventServiceImplement implements EventService {

    private final EventRepository eventRepository;
    private final CloudinaryService cloudinaryService;
    private final EventSearchService searchService;
    private final ClubClient clubMemberClient;
    private final NotificationSender notificationSender;


    @Override
    public Page<EventResponse> getAllEvents(Pageable pageable,
            String keyword,
            String status,
            LocalDate fromDate,
            LocalDate toDate) {

        // Lấy tất cả event, áp dụng pageable trực tiếp
        Page<Event> eventsPage = eventRepository.findAll(pageable);

        // Map Entity -> Response
        return eventsPage.map(EventMapper::toResponse);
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

        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not logged in"));

        validateEventTime(request);

        if (request.getOrganizers() == null || request.getOrganizers().isEmpty()) {
            throw new IllegalArgumentException("Organizers must not be empty");
        }

        boolean isPresidentOfAnyClub = request.getOrganizers().stream()
                .anyMatch(clubId -> {
                    try {
                        return clubMemberClient.isPresidentOfClub(clubId, userId);
                    } catch (Exception e) {
                        return false;
                    }
                });

        if (!isPresidentOfAnyClub) {
            throw new RuntimeException("Creator must be president of at least one organizing club");
        }

        Event event = EventMapper.toEntity(request);
        event.setCreatedBy(userId);
        event.setStatus(EventStatus.PENDING);

        // Organizers
        Set<EventOrganizer> organizers = request.getOrganizers().stream().map(clubId -> {
            EventOrganizer eo = new EventOrganizer();
            eo.setEvent(event);
            eo.setClubId(clubId);
            try {
                boolean isPresident = clubMemberClient.isPresidentOfClub(clubId, userId);
                eo.setStatus(isPresident ? OrganizerStatus.JOINED : OrganizerStatus.INVITED);
            } catch (Exception e) {
                eo.setStatus(OrganizerStatus.INVITED);
            }
            return eo;
        }).collect(Collectors.toSet());
        event.setOrganizers(organizers);

        // Plan & location text
        event.setPlan(request.getPlan());
        event.setLocation(request.getLocation());

        // Signature file
        if (request.getSignatureFile() != null) {
            event.setSignatureUrl(cloudinaryService.uploadDocument(request.getSignatureFile()));
        }

        // Budget
        event.setBudget(request.getBudget());

        // Images
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            Set<EventImage> images = request.getImages().stream()
                    .map(file -> {
                        EventImage img = new EventImage();
                        img.setEvent(event);
                        img.setImageUrl(cloudinaryService.uploadImage(file));
                        return img;
                    }).collect(Collectors.toSet());
            event.setImages(images);
        }

        Event saved = eventRepository.save(event);

        notificationSender.sendNotificationToAdmin(
                event.getCreatedBy() + " has submitted a new event creation request: " + event.getName(),
                null);

        return EventMapper.toDetailResponse(saved);
    }

    @Override
    @Transactional
    public EventResponse approveEvent(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        if (event.getStatus() == EventStatus.ACTIVE)
            throw new RuntimeException("Already approved");
        if (event.getStatus() == EventStatus.REJECTED)
            throw new RuntimeException("Cannot approve rejected");
        event.setStatus(EventStatus.ACTIVE);
        notificationSender.sendNotification(
                event.getCreatedBy(),
                "Your club event " + event.getName() + " has been approved by Admin.",
                null);
        return EventMapper.toDetailResponse(eventRepository.save(event));
    }

    @Transactional
    public EventResponse rejectEvent(UUID eventId, String reason) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        if (event.getStatus() == EventStatus.REJECTED)
            throw new RuntimeException("Already rejected");
        if (event.getStatus() == EventStatus.ACTIVE)
            throw new RuntimeException("Cannot reject approved");

        event.setStatus(EventStatus.REJECTED);
        event.setRejectReason(reason);

        notificationSender.sendNotification(
                event.getCreatedBy(),
                "Your club event " + event.getName() + " has been rejected by Admin.",
                null);

        return EventMapper.toDetailResponse(eventRepository.save(event));
    }

    private void validateEventTime(EventCreateRequest request) {
        LocalDate today = LocalDate.now();
        if (request.getStartDate().isAfter(request.getEndDate()))
            throw new IllegalArgumentException("startDate cannot be after endDate");
        if (request.getStartDate().isBefore(today))
            throw new IllegalArgumentException("startDate cannot be in the past");
        if (request.getStartDate().isEqual(request.getEndDate()) &&
                !request.getStartTime().isBefore(request.getEndTime()))
            throw new IllegalArgumentException("For single-day events, startTime must be before endTime");
    }
}
