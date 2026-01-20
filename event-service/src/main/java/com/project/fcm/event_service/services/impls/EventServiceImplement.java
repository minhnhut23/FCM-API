package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.clients.ClubClient;
import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.ClubResponse;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.messages.EmailSender;
import com.project.fcm.event_service.messages.NotificationSender;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.EventImage;
import com.project.fcm.event_service.models.EventOrganizer;
import com.project.fcm.event_service.models.enums.EventStatus;
import com.project.fcm.event_service.models.enums.EventType;
import com.project.fcm.event_service.models.enums.OrganizerStatus;
import com.project.fcm.event_service.models.enums.OrganizerType;
import com.project.fcm.event_service.repositories.EventRepository;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EventServiceImplement implements EventService {

        private final EventRepository eventRepository;
        private final CloudinaryService cloudinaryService;
        private final ClubClient clubClient;
        private final NotificationSender notificationSender;
        private final EmailSender emailSender;

        @Override
        public Page<EventResponse> getAllEvents(
                        Pageable pageable,
                        String keyword,
                        String status,
                        LocalDate fromDate,
                        LocalDate toDate) {

                EventStatus eventStatus = null;

                if (status != null && !status.isBlank()) {
                        eventStatus = EventStatus.valueOf(status.toUpperCase());
                }

                Page<Event> page = eventRepository.getAllEventWithFilter(
                                keyword,
                                eventStatus,
                                fromDate,
                                toDate,
                                pageable);

                return page.map(EventMapper::toResponse);
        }

        @Override
        public Page<EventResponse> getEventsByClub(
                        UUID clubId,
                        EventStatus status,
                        Pageable pageable) {
                return eventRepository
                                .findEventsByClubAndEventStatus(
                                                List.of(clubId),
                                                OrganizerStatus.INVITED,
                                                status,
                                                pageable)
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

                boolean isAdmin = SecurityUtil.isCurrentUserAdmin();

                // ===== Lấy user hiện tại =====
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not logged in"));

                // ===== Validate thời gian =====
                validateEventTime(request);

                // ===== Xử lý organizers =====
                List<UUID> organizerIds = new ArrayList<>();

                if (!isAdmin) {
                        // NON-ADMIN: bắt buộc có organizer
                        if (request.getOrganizers() == null || request.getOrganizers().isEmpty()) {
                                throw new IllegalArgumentException("Organizers must not be empty");
                        }

                        organizerIds = request.getOrganizers()
                                        .stream()
                                        .map(UUID::fromString)
                                        .toList();
                } else {
                        // ADMIN: organizer là optional
                        if (request.getOrganizers() != null && !request.getOrganizers().isEmpty()) {
                                organizerIds = request.getOrganizers()
                                                .stream()
                                                .map(UUID::fromString)
                                                .toList();
                        }
                }

                // ===== Validate quyền club (NON-ADMIN) =====
                UUID primaryClubId = null;

                if (!isAdmin) {
                        primaryClubId = organizerIds.get(0);

                        List<UUID> userManagedClubIds = clubClient.getManagedClubIds();
                        if (!userManagedClubIds.contains(primaryClubId)) {
                                throw new RuntimeException("Creator must be admin or manager of the organizing club");
                        }
                }

                // ===== Check trùng event theo club =====
                for (UUID clubId : organizerIds) {
                        String eventNameTrimmed = request.getName().trim();

                        boolean exists = eventRepository.existsActiveEventInClub(
                                        clubId,
                                        eventNameTrimmed,
                                        LocalDate.now());

                        if (exists) {
                                ClubResponse club = clubClient.getClubById(clubId);
                                throw new IllegalArgumentException(
                                                "An event with the name '" + eventNameTrimmed +
                                                                "' already exists in the club '" + club.getName() +
                                                                "' and has not ended yet");
                        }
                }

                // ===== Map Event =====
                Event event = EventMapper.toEntity(request);
                event.setCreatedBy(userId);

                // ===== Set status =====
                if (isAdmin) {
                        event.setStatus(EventStatus.ACTIVE);
                } else {
                        event.setStatus(
                                        EventType.CLUB_EVENT.name().equals(request.getEventType())
                                                        ? EventStatus.ACTIVE
                                                        : EventStatus.PENDING);
                }

                // ===== Build organizers =====
                Set<EventOrganizer> organizers = new HashSet<>();

                if (!organizerIds.isEmpty()) {
                        if (isAdmin) {
                                // ADMIN: tất cả CO_HOST
                                organizers = organizerIds.stream()
                                                .map(clubId -> EventOrganizer.builder()
                                                                .event(event)
                                                                .clubId(clubId)
                                                                .organizerType(OrganizerType.CO_HOST)
                                                                .status(OrganizerStatus.JOINED)
                                                                .build())
                                                .collect(Collectors.toSet());
                        } else {
                                UUID finalPrimaryClubId = primaryClubId;
                                organizers = organizerIds.stream()
                                                .map(clubId -> {
                                                        boolean isPrimary = clubId.equals(finalPrimaryClubId);
                                                        return EventOrganizer.builder()
                                                                        .event(event)
                                                                        .clubId(clubId)
                                                                        .organizerType(
                                                                                        isPrimary
                                                                                                        ? OrganizerType.MAIN
                                                                                                        : OrganizerType.CO_HOST)
                                                                        .status(
                                                                                        isPrimary
                                                                                                        ? OrganizerStatus.JOINED
                                                                                                        : OrganizerStatus.JOINED)
                                                                        .build();
                                                })
                                                .collect(Collectors.toSet());
                        }
                }

                event.setOrganizers(organizers);

                // ===== Upload signature =====
                if (request.getSignatureFile() != null) {
                        event.setSignatureUrl(
                                        cloudinaryService.uploadDocument(request.getSignatureFile()));
                }

                // ===== Upload images =====
                if (request.getImages() != null && !request.getImages().isEmpty()) {
                        Set<EventImage> images = request.getImages().stream()
                                        .map(file -> EventImage.builder()
                                                        .event(event)
                                                        .imageUrl(cloudinaryService.uploadImage(file))
                                                        .build())
                                        .collect(Collectors.toSet());
                        event.setImages(images);
                }

                // ===== Save =====
                Event saved = eventRepository.save(event);

                // ===== Notify & Email (NON-ADMIN ONLY) =====
                if (!isAdmin) {
                        notificationSender.sendNotificationToAdmin(
                                        "New event creation request: " + event.getName(),
                                        "/event/detail/" + event.getId());

                        Map<String, Object> variables = Map.of(
                                        "eventName", event.getName(),
                                        "eventStartTime", event.getStartDate() + " " + event.getStartTime(),
                                        "eventEndTime", event.getEndDate() + " " + event.getEndTime(),
                                        "eventLocation", event.getLocation());

                        emailSender.sendEmail(
                                        event.getCreatedBy(),
                                        organizerIds.get(0),
                                        "[FCM SYSTEM] Event Approval Request",
                                        "create-event-request",
                                        variables);
                }

                return EventMapper.toDetailResponse(saved);
        }

        @Override
        @Transactional
        public EventResponse approveEvent(UUID eventId, String note) {
                if (!SecurityUtil.isCurrentUserAdmin()) {
                        throw new RuntimeException("Only admin can approve events");
                }

                Event event = eventRepository.findById(eventId)
                                .orElseThrow(() -> new RuntimeException("Event not found"));

                if (event.getStatus() == EventStatus.ACTIVE)
                        throw new RuntimeException("Already approved");
                if (event.getStatus() == EventStatus.REJECTED)
                        throw new RuntimeException("Cannot approve rejected");

                event.setStatus(EventStatus.ACTIVE);
                if (note != null && !note.isBlank()) {
                        event.setNote(note);
                }

                // notificationSender.sendNotification(
                // event.getCreatedBy(),
                // "Your club event " + event.getName() + " has been approved by Admin.",
                // "/event/detail/" + event.getId());

                // EventOrganizer mainOrganizer = event.getOrganizers().stream()
                // .filter(o -> o.getOrganizerType() == OrganizerType.MAIN)
                // .findFirst()
                // .orElseThrow(() -> new RuntimeException("MAIN organizer not found"));

                // Map<String, Object> variables = Map.of(
                // "eventName", event.getName());
                // emailSender.sendEmail(event.getCreatedBy(),
                // mainOrganizer.getClubId(),
                // "[FCM SYSTEM] Event approval",
                // "approved-event-request",
                // variables);

                return EventMapper.toDetailResponse(eventRepository.save(event));
        }

        @Override
        @Transactional
        public EventResponse rejectEvent(UUID eventId, String reason) {
                Event event = eventRepository.findById(eventId)
                                .orElseThrow(() -> new RuntimeException("Event not found"));

                if (event.getStatus() == EventStatus.REJECTED)
                        throw new RuntimeException("Already rejected");
                if (event.getStatus() == EventStatus.ACTIVE)
                        throw new RuntimeException("Cannot reject approved");

                event.setStatus(EventStatus.REJECTED);
                if (reason != null && !reason.isBlank()) {
                        event.setNote(reason); // trước là rejectReason
                }

                notificationSender.sendNotification(
                                event.getCreatedBy(),
                                "Your club event " + event.getName() + " has been rejected by Admin.",
                                null);

                // EventOrganizer mainOrganizer = event.getOrganizers().stream()
                // .filter(o -> o.getOrganizerType() == OrganizerType.MAIN)
                // .findFirst()
                // .orElseThrow(() -> new RuntimeException("MAIN organizer not found"));

                // Map<String, Object> variables = Map.of(
                // "eventName", event.getName(),
                // "reason", event.getNote());
                // emailSender.sendEmail(event.getCreatedBy(),
                // mainOrganizer.getClubId(),
                // "[FCM SYSTEM] Event result",
                // "reject-event-request",
                // variables);

                return EventMapper.toDetailResponse(eventRepository.save(event));
        }

        private void validateEventTime(EventCreateRequest request) {
                LocalDate today = LocalDate.now();

                if (request.getStartDate().isAfter(request.getEndDate())) {
                        throw new IllegalArgumentException("startDate cannot be after endDate");
                }

                if (request.getStartDate().isBefore(today)) {
                        throw new IllegalArgumentException("startDate cannot be in the past");
                }

                if (request.getStartDate().isEqual(request.getEndDate()) &&
                                !request.getStartTime().isBefore(request.getEndTime())) {
                        throw new IllegalArgumentException("For single-day events, startTime must be before endTime");
                }
        }

        @Override
        public Page<EventResponse> getManagedEvents(Pageable pageable) {

                List<UUID> clubIds = clubClient.getManagedClubIds();

                if (clubIds.isEmpty()) {
                        return Page.empty(pageable);
                }

                return eventRepository
                                .findEventsByClubAndEventStatus(
                                                clubIds,
                                                OrganizerStatus.INVITED,
                                                EventStatus.ACTIVE,
                                                pageable)
                                .map(EventMapper::toResponse);
        }

        public boolean isManagerOfEvent(Event event) {

                UUID userId = SecurityUtil.getCurrentUserId().orElse(null);
                if (userId == null) {
                        return false;
                }

                // Các club mà user là manager / president
                List<UUID> managedClubIds = clubClient.getManagedClubIds();
                if (managedClubIds == null || managedClubIds.isEmpty()) {
                        return false;
                }

                List<UUID> organizerClubIds = event.getOrganizers()
                                .stream()
                                .filter(o -> o.getStatus() == OrganizerStatus.JOINED)
                                .map(EventOrganizer::getClubId)
                                .toList();

                if (organizerClubIds.isEmpty()) {
                        return false;
                }

                // Check giao nhau
                return organizerClubIds.stream()
                                .anyMatch(managedClubIds::contains);
        }

}
