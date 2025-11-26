package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.dtos.requests.EventParticipantRequest;
import com.project.fcm.event_service.dtos.responses.EventParticipantResponse;
import com.project.fcm.event_service.dtos.responses.EventResponse;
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
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class EventParticipantServiceImpl implements EventParticipantService {

    private final EventParticipantRepository participantRepository;
    private final EventRepository eventRepository;

    @Override
    public EventParticipantResponse joinEvent(EventParticipantRequest request) {
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("Unauthorized"));

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // Kiểm tra nếu đã tham gia rồi
        participantRepository.findByEventIdAndUserId(request.getEventId(), userId)
                .ifPresent(p -> {
                    throw new RuntimeException("You have already joined this event");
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
    public EventParticipantResponse cancelJoinEvent(EventParticipantRequest request) {
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("Unauthorized"));

        EventParticipant participant = participantRepository
                .findByEventIdAndUserId(request.getEventId(), userId)
                .orElseThrow(() -> new RuntimeException("You haven't joined this event"));

        participantRepository.delete(participant);
        return EventParticipantMapper.toResponse(participant);
    }

    @Override
    public EventParticipantResponse markAttendance(UUID eventId) {
        // ✅ Lấy userId từ Security (không truyền qua controller)
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("Unauthorized"));

        EventParticipant participant = participantRepository
                .findByEventIdAndUserId(eventId, userId)
                .orElseThrow(() -> new RuntimeException("You are not a participant of this event"));

        participant.setStatus(ParticipantStatus.ATTENDED);
        participant.setAttendedAt(LocalDateTime.now());

        participantRepository.save(participant);
        return EventParticipantMapper.toResponse(participant);
    }

    @Override
    public Page<EventParticipantResponse> getParticipants(UUID eventId, ParticipantStatus status, Pageable pageable) {
        Page<EventParticipant> participants;

        if (status != null) {
            participants = participantRepository.findAllByEventIdAndStatus(eventId, status, pageable);
        } else {
            participants = participantRepository.findAllByEventId(eventId, pageable);
        }

        return participants.map(EventParticipantMapper::toResponse);
    }

    @Override
    public Page<EventResponse> getMyEvents(Pageable pageable) {
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("Unauthorized"));

        Page<EventParticipant> participants = participantRepository.findAllByUserId(userId, pageable);

        return participants.map(p -> EventMapper.toResponse(p.getEvent()));
    }

}
