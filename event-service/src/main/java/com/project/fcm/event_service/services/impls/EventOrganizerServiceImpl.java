package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.dtos.requests.EventOrganizerRequest;
import com.project.fcm.event_service.dtos.responses.EventOrganizerResponse;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.EventOrganizer;
import com.project.fcm.event_service.models.enums.OrganizerStatus;
import com.project.fcm.event_service.repositories.EventOrganizerRepository;
import com.project.fcm.event_service.repositories.EventRepository;
import com.project.fcm.event_service.services.EventOrganizerService;
import com.project.fcm.event_service.utils.mappers.EventOrganizerMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class EventOrganizerServiceImpl implements EventOrganizerService {

        private final EventRepository eventRepository;
        private final EventOrganizerRepository organizerRepository;

        @Override
        public EventOrganizerResponse inviteClub(UUID eventId, EventOrganizerRequest request) {
                Event event = eventRepository.findById(eventId)
                                .orElseThrow(() -> new EntityNotFoundException("Event not found"));

                EventOrganizer organizer = EventOrganizer.builder()
                                .event(event)
                                .clubId(request.getClubId())
                                .organizerType(request.getOrganizerType())
                                .status(request.getOrganizerType().name().equals("SCHOOL")
                                                ? OrganizerStatus.JOINED
                                                : OrganizerStatus.INVITED)
                                .joinedAt(request.getOrganizerType().name().equals("SCHOOL")
                                                ? LocalDateTime.now()
                                                : null)
                                .build();

                return EventOrganizerMapper.toResponse(organizerRepository.save(organizer));
        }

        @Override
        public EventOrganizerResponse respondInvitation(UUID organizerId, boolean join) {
                EventOrganizer organizer = organizerRepository.findById(organizerId)
                                .orElseThrow(() -> new EntityNotFoundException("Organizer not found"));

                organizer.setStatus(join ? OrganizerStatus.JOINED : OrganizerStatus.DECLINED);
                organizer.setJoinedAt(join ? LocalDateTime.now() : null);

                return EventOrganizerMapper.toResponse(organizerRepository.save(organizer));
        }

        @Override
        public List<EventOrganizerResponse> getOrganizersByEvent(UUID eventId) {
                return EventOrganizerMapper.toResponses(organizerRepository.findByEventId(eventId));
        }
}
