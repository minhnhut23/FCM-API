package com.project.fcm.event_service.utils.mappers;

import com.project.fcm.event_service.dtos.responses.EventParticipantResponse;
import com.project.fcm.event_service.models.EventParticipant;

public class EventParticipantMapper {

    public static EventParticipantResponse toResponse(EventParticipant entity) {
        if (entity == null)
            return null;
        return EventParticipantResponse.builder()
                .id(entity.getId())
                .eventId(entity.getEvent().getId())
                .userId(entity.getUserId())
                .status(entity.getStatus())
                .joinedAt(entity.getJoinedAt())
                .attendedAt(entity.getAttendedAt())
                .build();
    }
}
