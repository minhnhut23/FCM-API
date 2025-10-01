package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.dtos.requests.EventRequest;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.repositories.EventRepository;
import com.project.fcm.event_service.services.EventService;
import com.project.fcm.event_service.utils.mappers.EventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EventServiceImplement implements EventService {

    private final EventRepository eventRepository;

    @Override
    public EventResponse createEvent(EventRequest request) {
        Event event = EventMapper.toEntity(request);
        Event saved = eventRepository.save(event);
        return EventMapper.toResponse(saved);
    }

    @Override
    public EventResponse updateEvent(UUID id, EventRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        EventMapper.updateEntityFromRequest(event, request);

        Event updated = eventRepository.save(event);
        return EventMapper.toResponse(updated);
    }

    @Override
    public EventResponse getEventById(UUID id) {
        return eventRepository.findById(id)
                .map(EventMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }

    @Override
    public List<EventResponse> getEventsByClub(UUID clubId) {
        return eventRepository.findByClubId(clubId)
                .stream()
                .map(EventMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteEvent(UUID id) {
        if (!eventRepository.existsById(id)) {
            throw new RuntimeException("Event not found");
        }
        eventRepository.deleteById(id);
    }
}
