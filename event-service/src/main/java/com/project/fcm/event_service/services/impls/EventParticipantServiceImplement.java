package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.dtos.responses.EventParticipantResponse;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.dtos.responses.ParticipationCheckResponse;
import com.project.fcm.event_service.messages.NotificationSender;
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

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class EventParticipantServiceImplement implements EventParticipantService {

        private final EventParticipantRepository participantRepository;
        private final EventRepository eventRepository;
        private final NotificationSender notificationSender;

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
        public EventParticipantResponse cancelJoinEvent(UUID eventId) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                                "Unauthorized"));

                EventParticipant participant = participantRepository.findByEventIdAndUserId(eventId, userId)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "You haven't joined this event"));

                participantRepository.delete(participant);
                return EventParticipantMapper.toResponse(participant);
        }

        @Override
        public EventParticipantResponse markAttendance(UUID eventId) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                                "Unauthorized"));

                EventParticipant participant = participantRepository.findByEventIdAndUserId(eventId, userId)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "You are not a participant"));

                participant.setStatus(ParticipantStatus.ATTENDED);
                participant.setAttendedAt(LocalDateTime.now());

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
}
