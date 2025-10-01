package com.project.fcm.event_service.utils.mappers;

import com.project.fcm.event_service.dtos.responses.EventOrganizerResponse;
import com.project.fcm.event_service.models.EventOrganizer;

import java.util.List;
import java.util.stream.Collectors;

public final class EventOrganizerMapper {

    private EventOrganizerMapper() {
    }

    public static EventOrganizerResponse toResponse(EventOrganizer e) {
        if (e == null)
            return null;

        return EventOrganizerResponse.builder()
                .id(e.getId())
                .eventId(e.getEvent().getId())
                .clubId(e.getClubId())
                .organizerType(e.getOrganizerType())
                .status(e.getStatus())
                .joinedAt(e.getJoinedAt())
                .build();
    }

    public static List<EventOrganizerResponse> toResponses(List<EventOrganizer> organizers) {
        return organizers.stream()
                .map(EventOrganizerMapper::toResponse)
                .collect(Collectors.toList());
    }
}
