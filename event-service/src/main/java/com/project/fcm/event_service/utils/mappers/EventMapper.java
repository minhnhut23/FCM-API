package com.project.fcm.event_service.utils.mappers;

import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.*;
import com.project.fcm.event_service.models.*;
import com.project.fcm.event_service.models.enums.EventStatus;
import com.project.fcm.event_service.models.enums.EventType;

import java.util.List;
import java.util.stream.Collectors;

public final class EventMapper {

        public static EventResponse toResponse(Event event) {
                if (event == null)
                        return null;

                List<String> images = event.getImages().stream()
                                .map(EventImage::getImageUrl)
                                .limit(1)
                                .collect(Collectors.toList());

                List<EventOrganizerResponse> organizers = event.getOrganizers().stream()
                                .map(EventMapper::toOrganizerResponse)
                                .collect(Collectors.toList());

                return EventResponse.builder()
                                .id(event.getId())
                                .name(event.getName())
                                .introduction(event.getIntroduction())
                                .content(event.getContent())
                                .startDate(event.getStartDate())
                                .endDate(event.getEndDate())
                                .startTime(event.getStartTime())
                                .endTime(event.getEndTime())
                                .status(event.getStatus() != null ? event.getStatus().name() : null)
                                .eventType(event.getEventType() != null ? event.getEventType().name() : null)
                                .images(images)
                                .organizers(organizers)
                                .note(event.getNote())
                                .build();
        }

        public static EventResponse toDetailResponse(Event event) {
                if (event == null)
                        return null;

                List<String> images = event.getImages().stream()
                                .map(EventImage::getImageUrl)
                                .collect(Collectors.toList());

                List<EventOrganizerResponse> organizers = event.getOrganizers().stream()
                                .map(EventMapper::toOrganizerResponse)
                                .collect(Collectors.toList());

                return EventResponse.builder()
                                .id(event.getId())
                                .name(event.getName())
                                .introduction(event.getIntroduction())
                                .content(event.getContent())
                                .startDate(event.getStartDate())
                                .endDate(event.getEndDate())
                                .startTime(event.getStartTime())
                                .endTime(event.getEndTime())
                                .status(event.getStatus() != null ? event.getStatus().name() : null)
                                .eventType(event.getEventType() != null ? event.getEventType().name() : null)
                                .createdBy(event.getCreatedBy())
                                .budget(event.getBudget())
                                .plan(event.getPlan())
                                .location(event.getLocation())
                                .signatureUrl(event.getSignatureUrl())
                                .images(images)
                                .organizers(organizers)
                                .note(event.getNote())
                                .build();
        }

        private static EventOrganizerResponse toOrganizerResponse(EventOrganizer organizer) {
                if (organizer == null)
                        return null;
                return EventOrganizerResponse.builder()
                                .clubId(organizer.getClubId())
                                .organizerType(organizer.getOrganizerType() != null
                                                ? organizer.getOrganizerType().name()
                                                : null)
                                .status(organizer.getStatus() != null
                                                ? organizer.getStatus().name()
                                                : null)
                                .build();
        }

        public static Event toEntity(EventCreateRequest request) {
                if (request == null)
                        return null;
                return Event.builder()
                                .name(request.getName())
                                .introduction(request.getIntroduction())
                                .content(request.getContent())
                                .startDate(request.getStartDate())
                                .endDate(request.getEndDate())
                                .startTime(request.getStartTime())
                                .endTime(request.getEndTime())
                                .status(EventStatus.PENDING)
                                .budget(request.getBudget())
                                .eventType(request.getEventType() != null ? EventType.valueOf(request.getEventType())
                                                : null)
                                .plan(request.getPlan())
                                .location(request.getLocation())
                                .build();
        }
}
