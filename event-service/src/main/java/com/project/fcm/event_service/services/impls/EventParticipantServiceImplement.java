package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.clients.UserClient;
import com.project.fcm.event_service.dtos.responses.EventParticipantResponse;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.dtos.responses.EventStatisticItem;
import com.project.fcm.event_service.dtos.responses.EventStatisticsResponse;
import com.project.fcm.event_service.dtos.responses.ParticipationCheckResponse;
import com.project.fcm.event_service.messages.NotificationSender;
import com.project.fcm.event_service.dtos.responses.UserResponse;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.EventParticipant;
import com.project.fcm.event_service.models.enums.ParticipantStatus;
import com.project.fcm.event_service.repositories.EventParticipantRepository;
import com.project.fcm.event_service.repositories.EventRepository;
import com.project.fcm.event_service.services.EventParticipantService;
import com.project.fcm.event_service.utils.SecurityUtil;
import com.project.fcm.event_service.utils.mappers.EventMapper;
import com.project.fcm.event_service.utils.mappers.EventParticipantMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EventParticipantServiceImplement implements EventParticipantService {

        private final EventParticipantRepository participantRepository;
        private final EventRepository eventRepository;
        private final NotificationSender notificationSender;
        private final UserClient userClient;

        @Override
        public EventParticipantResponse joinEvent(UUID eventId) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                                "Unauthorized"));

                Event event = eventRepository.findById(eventId)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Event not found"));

                participantRepository.findByEventIdAndUserId(eventId, userId)
                                .ifPresent(p -> {
                                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                                        "Already joined this event");
                                });

                EventParticipant participant = EventParticipant.builder()
                                .event(event)
                                .userId(userId)
                                .status(ParticipantStatus.JOINED)
                                .joinedAt(LocalDateTime.now())
                                .build();

                participantRepository.save(participant);
                return EventParticipantMapper.toResponse(participant);
        }

        @Override
        @Transactional
        public EventParticipantResponse cancelJoinEvent(UUID eventId) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new IllegalStateException("Unauthorized"));

                EventParticipant participant = participantRepository
                                .findByEventIdAndUserId(eventId, userId)
                                .orElseThrow(() -> new IllegalStateException(
                                                "You haven't joined this event"));

                Event event = participant.getEvent();

                LocalDate today = LocalDate.now();
                LocalTime now = LocalTime.now();

                boolean eventStarted = today.isAfter(event.getStartDate()) ||
                                (today.isEqual(event.getStartDate())
                                                && now.compareTo(event.getStartTime()) >= 0);

                if (eventStarted) {
                        throw new IllegalStateException("Event has already started");
                }

                participantRepository.delete(participant);
                return EventParticipantMapper.toResponse(participant);
        }

        @Override
        @Transactional
        public EventParticipantResponse checkIn(UUID eventId) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new IllegalArgumentException("Unauthorized"));

                Event event = eventRepository.findById(eventId)
                                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

                LocalDateTime now = LocalDateTime.now();
                LocalDateTime eventStart = LocalDateTime.of(event.getStartDate(), event.getStartTime());
                if (now.isBefore(eventStart)) {
                        throw new IllegalArgumentException("Event has not started yet");
                }

                EventParticipant participant = participantRepository.findByEventIdAndUserId(eventId, userId)
                                .orElseThrow(() -> new IllegalArgumentException("You are not a participant"));

                participant.setStatus(ParticipantStatus.ATTENDED);
                participant.setAttendedAt(now);

                participantRepository.save(participant);
                return EventParticipantMapper.toResponse(participant);
        }

        @Override
        public List<EventParticipantResponse> searchParticipants(
                        UUID eventId,
                        String keyword) {
                // search user từ identity-service
                Page<UserResponse> users = userClient.searchUsers(keyword, 0, 50);

                List<UUID> userIds = users.getContent()
                                .stream()
                                .map(UserResponse::getId)
                                .toList();

                if (userIds.isEmpty()) {
                        return List.of();
                }

                // lọc participant theo event
                return participantRepository
                                .findByEventIdAndUserIdIn(eventId, userIds)
                                .stream()
                                .map(EventParticipantMapper::toResponse)
                                .toList();
        }

        @Override
        @Transactional
        public EventParticipantResponse markAttendanceByManager(UUID participantId) {

                // ===== Lấy participant =====
                EventParticipant participant = participantRepository.findById(participantId)
                                .orElseThrow(() -> new IllegalArgumentException("Participant not found"));

                // ===== Kiểm tra thời gian sự kiện =====
                Event event = participant.getEvent();
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime eventStart = LocalDateTime.of(
                                event.getStartDate(),
                                event.getStartTime());

                if (now.isBefore(eventStart)) {
                        throw new IllegalArgumentException("Event has not started yet");
                }

                // ===== Toggle attendance =====
                if (participant.getStatus() == ParticipantStatus.ATTENDED) {
                        // Đã điểm danh → hoàn tác
                        participant.setStatus(ParticipantStatus.JOINED); // hoặc JOINED
                        participant.setAttendedAt(null);
                } else {
                        // Chưa điểm danh → điểm danh
                        participant.setStatus(ParticipantStatus.ATTENDED);
                        participant.setAttendedAt(now);
                }

                participantRepository.save(participant);
                return EventParticipantMapper.toResponse(participant);
        }

        @Override
        public Page<EventParticipantResponse> getParticipants(UUID eventId, ParticipantStatus status,
                        Pageable pageable) {
                Page<EventParticipant> participants = (status != null)
                                ? participantRepository.findAllByEventIdAndStatus(eventId, status, pageable)
                                : participantRepository.findAllByEventId(eventId, pageable);

                return participants.map(EventParticipantMapper::toResponse);
        }

        @Override
        public Page<EventResponse> getMyEvents(Pageable pageable) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                                "Unauthorized"));

                Page<EventParticipant> participants = participantRepository.findAllByUserId(userId, pageable);
                return participants.map(p -> EventMapper.toDetailResponse(p.getEvent()));
        }

        @Override
        public Page<EventResponse> getEventsByUserId(UUID userId, Pageable pageable) {

                Page<EventParticipant> participants = participantRepository.findAllByUserId(userId, pageable);

                return participants.map(p -> EventMapper.toDetailResponse(p.getEvent()));
        }

        @Override
        public ParticipationCheckResponse checkMyParticipation(UUID eventId) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                                "Unauthorized"));

                return participantRepository.findByEventIdAndUserId(eventId, userId)
                                .map(participant -> new ParticipationCheckResponse(
                                                true,
                                                participant.getStatus() == ParticipantStatus.ATTENDED))
                                .orElse(new ParticipationCheckResponse(false, false));
        }

        @Override
        public EventStatisticsResponse getUserEventStatistics(UUID userId, LocalDate startDate, LocalDate endDate) {
                System.out.println("Request = " + userId + " | " + startDate + " | " + endDate);
                // 1. Lấy tất cả event participant của user trong khoảng
                List<EventParticipant> participants = participantRepository.findByUserIdAndEvent_StartDateBetween(
                                userId, startDate,
                                endDate);
                System.out.println("******************Participants size = " + participants.size());
                System.out.println("COUNT = " + participantRepository.countParticipants());

                participants.forEach(p -> {
                        System.out.println("---- PARTICIPANT ----");
                        System.out.println("ParticipantId = " + p.getId());
                        System.out.println("Status        = " + p.getStatus());
                        System.out.println("EventId       = " + (p.getEvent() != null ? p.getEvent().getId() : null));
                        System.out.println("EventName     = " + (p.getEvent() != null ? p.getEvent().getName() : null));
                        System.out.println("EventType     = "
                                        + (p.getEvent() != null ? p.getEvent().getEventType() : null));
                        System.out.println("StartDate     = "
                                        + (p.getEvent() != null ? p.getEvent().getStartDate() : null));
                });

                // 2. Tổng số event tham gia
                long totalJoined = participants.size();

                // 3. Tổng số event đã điểm danh
                long totalAttended = participants.stream()
                                .filter(p -> p.getStatus() == ParticipantStatus.ATTENDED)
                                .count();

                // 4. Phân loại theo eventType
                Map<String, Integer> joinedByType = participants.stream()
                                .filter(p -> p.getEvent() != null && p.getEvent().getEventType() != null)
                                .collect(Collectors.groupingBy(
                                                p -> p.getEvent().getEventType().name(),
                                                Collectors.summingInt(e -> 1)));

                Map<String, Integer> attendedByType = participants.stream()
                                .filter(p -> p.getStatus() == ParticipantStatus.ATTENDED)
                                .collect(Collectors.groupingBy(
                                                p -> p.getEvent().getEventType().name(),
                                                Collectors.summingInt(e -> 1)));

                // 5. Danh sách chi tiết event + attended
                List<EventStatisticItem> eventsJoined = participants.stream()
                                .map(p -> EventStatisticItem.builder()
                                                .eventId(p.getEvent().getId())
                                                .eventName(p.getEvent().getName())
                                                .eventType(p.getEvent().getEventType()) // enum EventType
                                                .eventDate(p.getEvent().getStartDate()) // chỉ cần startDate
                                                .attended(p.getStatus() == ParticipantStatus.ATTENDED)
                                                .build())
                                .toList();

                // 6. Build response
                return EventStatisticsResponse.builder()
                                .totalJoined(totalJoined)
                                .totalAttended(totalAttended)
                                .joinedByType(joinedByType)
                                .attendedByType(attendedByType)
                                .eventsJoined(eventsJoined)
                                .build();
        }
}
