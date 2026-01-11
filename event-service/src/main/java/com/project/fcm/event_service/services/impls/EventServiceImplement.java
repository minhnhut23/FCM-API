package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.clients.ClubClient;
import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.messages.EmailSender;
import com.project.fcm.event_service.messages.NotificationSender;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.EventImage;
import com.project.fcm.event_service.models.EventOrganizer;
import com.project.fcm.event_service.models.enums.EventStatus;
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
                return eventRepository
                                .findDistinctByOrganizers_ClubIdInAndOrganizers_StatusNot(List.of(clubId),
                                                OrganizerStatus.INVITED,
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

                // ===== Lấy user hiện tại =====
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not logged in"));

                // ===== Validate thời gian =====
                validateEventTime(request); // nếu sai sẽ throw IllegalArgumentException bên trong

                // ===== Validate organizers =====
                if (request.getOrganizers() == null || request.getOrganizers().isEmpty()) {
                        throw new IllegalArgumentException("Organizers must not be empty");
                }

                // Chuyển danh sách organizer string sang UUID
                List<UUID> organizerIds = request.getOrganizers()
                                .stream()
                                .map(UUID::fromString)
                                .toList();

                // ===== Lấy danh sách CLB mà user là President & Manager =====
                List<UUID> managedClubIds = clubClient.getManagedClubIds();
                // ===== Check quyền tạo =====
                boolean isAdmin = SecurityUtil.isCurrentUserAdmin();
                boolean hasPermission = isAdmin
                                || organizerIds.stream()
                                                .anyMatch(clubId -> managedClubIds.contains(clubId));
                if (!hasPermission) {
                        throw new RuntimeException(
                                        "Creator must be admin or president/manager of at least one organizing club");
                }

                // ===== Tạo entity Event từ mapper (đã parse eventType) =====
                Event event = EventMapper.toEntity(request);
                event.setCreatedBy(userId);
                event.setStatus(EventStatus.PENDING);

                Set<EventOrganizer> organizers = new HashSet<>();

                if (isAdmin) {
                        // ADMIN: không có MAIN
                        organizers = organizerIds.stream()
                                        .map(clubId -> EventOrganizer.builder()
                                                        .event(event)
                                                        .clubId(clubId)
                                                        .organizerType(OrganizerType.CO_HOST)
                                                        .status(OrganizerStatus.JOINED)
                                                        .build())
                                        .collect(Collectors.toSet());

                } else {
                        // NON-ADMIN: bắt buộc có MAIN
                        UUID primaryClub = organizerIds.get(0);

                        if (!managedClubIds.contains(primaryClub)) {
                                throw new RuntimeException(
                                                "User has no permission for the main organizing club");
                        }

                        organizers = organizerIds.stream()
                                        .map(clubId -> {
                                                boolean isPrimary = clubId.equals(primaryClub);
                                                return EventOrganizer.builder()
                                                                .event(event)
                                                                .clubId(clubId)
                                                                .organizerType(isPrimary
                                                                                ? OrganizerType.MAIN
                                                                                : OrganizerType.CO_HOST)
                                                                .status(isPrimary
                                                                                ? OrganizerStatus.JOINED
                                                                                : OrganizerStatus.INVITED)
                                                                .build();
                                        })
                                        .collect(Collectors.toSet());
                }

                event.setOrganizers(organizers);

                // ===== Upload signature =====
                if (request.getSignatureFile() != null) {
                        event.setSignatureUrl(cloudinaryService.uploadDocument(request.getSignatureFile()));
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

                // ===== Lưu vào database và trả response =====
                Event saved = eventRepository.save(event);

                // ===== Gửi notification cho admin =====
                notificationSender.sendNotificationToAdmin(
                                event.getCreatedBy() + " has submitted a new event creation request: "
                                                + event.getName(),
                                "http://localhost:666/event/detail/" + event.getId());

                Map<String, Object> variables = Map.of(
                                "eventName", event.getName(),
                                "eventStartTime", event.getStartDate() + " " + event.getStartTime(),
                                "eventEndTime", event.getEndDate() + " " + event.getEndTime(),
                                "eventLocation", event.getLocation());
                emailSender.sendEmail(event.getCreatedBy(),
                                organizerIds.get(0),
                                "[FCM SYSTEM] Event Approval Request",
                                "create-event-request",
                                variables);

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

                notificationSender.sendNotification(
                                event.getCreatedBy(),
                                "Your club event " + event.getName() + " has been approved by Admin.",
                                "/event/detail/" + event.getId());

                EventOrganizer mainOrganizer = event.getOrganizers().stream()
                                .filter(o -> o.getOrganizerType() == OrganizerType.MAIN)
                                .findFirst()
                                .orElseThrow(() -> new RuntimeException("MAIN organizer not found"));

                Map<String, Object> variables = Map.of(
                                "eventName", event.getName());
                emailSender.sendEmail(event.getCreatedBy(),
                                mainOrganizer.getClubId(),
                                "[FCM SYSTEM] Event approval",
                                "approved-event-request",
                                variables);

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

                EventOrganizer mainOrganizer = event.getOrganizers().stream()
                                .filter(o -> o.getOrganizerType() == OrganizerType.MAIN)
                                .findFirst()
                                .orElseThrow(() -> new RuntimeException("MAIN organizer not found"));

                Map<String, Object> variables = Map.of(
                                "eventName", event.getName(),
                                "reason", event.getNote());
                emailSender.sendEmail(event.getCreatedBy(),
                                mainOrganizer.getClubId(),
                                "Event Creation Rejected",
                                "[FCM SYSTEM] Event result",
                                variables);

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
                                .findDistinctByOrganizers_ClubIdInAndOrganizers_StatusNot(
                                                clubIds,
                                                OrganizerStatus.INVITED,
                                                pageable)
                                .map(EventMapper::toResponse);
        }

}
