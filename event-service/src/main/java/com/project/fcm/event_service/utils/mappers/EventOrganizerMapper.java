package com.project.fcm.event_service.utils.mappers;

import com.project.fcm.event_service.dtos.responses.EventOrganizerResponse;
import com.project.fcm.event_service.models.EventOrganizer;

public class EventOrganizerMapper {

        private EventOrganizerMapper() {
        }

        public static EventOrganizerResponse toResponse(EventOrganizer eo) {
                return EventOrganizerResponse.builder()
                                .id(eo.getId())
                                .eventId(eo.getEvent().getId())
                                .clubId(eo.getClubId())
                                .organizerType(
                                                eo.getOrganizerType() != null
                                                                ? eo.getOrganizerType().name()
                                                                : null)
                                .status(
                                                eo.getStatus() != null
                                                                ? eo.getStatus().name()
                                                                : null)
                                .build();
        }
}
