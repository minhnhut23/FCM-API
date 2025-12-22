package com.project.fcm.event_service.utils.mappers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.*;
import com.project.fcm.event_service.models.*;
import com.project.fcm.event_service.models.enums.EventStatus;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public final class EventMapper {

        private EventMapper() {
        }

        private static final ObjectMapper objectMapper = new ObjectMapper();

        public static List<UUID> toUuidList(String json) {
                if (json == null || json.isBlank()) {
                        return List.of();
                }
                try {
                        return objectMapper.readValue(json, new TypeReference<List<UUID>>() {
                        });
                } catch (Exception e) {
                        throw new IllegalArgumentException("Invalid UUID JSON array");
                }
        }

        public static EventResponse toResponse(Event event) {
                if (event == null)
                        return null;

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
                                .createdBy(event.getCreatedBy())
                                .build();
        }

        public static EventResponse toDetailResponse(Event event) {
                if (event == null)
                        return null;

                List<EventImageResponse> images = event.getImages().stream()
                                .map(EventMapper::toImageResponse)
                                .collect(Collectors.toList());

                List<EventOrganizerResponse> organizers = event.getOrganizers().stream()
                                .map(EventMapper::toOrganizerResponse)
                                .collect(Collectors.toList());

                List<EventLocationResponse> locations = event.getLocations().stream()
                                .map(EventMapper::toEventLocationResponse)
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
                                .createdBy(event.getCreatedBy())
                                .images(images)
                                .organizers(organizers)
                                .locations(locations)
                                .build();
        }

        private static EventImageResponse toImageResponse(EventImage image) {
                if (image == null)
                        return null;
                return EventImageResponse.builder()
                                .id(image.getId())
                                .imageUrl(image.getImageUrl())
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

        private static EventLocationResponse toEventLocationResponse(EventLocation eventLocation) {
                if (eventLocation == null)
                        return null;
                return EventLocationResponse.builder()
                                .id(eventLocation.getId())
                                .date(eventLocation.getDate())
                                .startTime(eventLocation.getStartTime())
                                .endTime(eventLocation.getEndTime())
                                .note(eventLocation.getNote())
                                .location(toLocationResponse(eventLocation.getLocation()))
                                .build();
        }

        private static LocationResponse toLocationResponse(Location location) {
                if (location == null)
                        return null;
                return LocationResponse.builder()
                                .id(location.getId())
                                .name(location.getName())
                                .area(location.getArea() != null ? location.getArea().name() : null)
                                .capacity(location.getCapacity())
                                .build();
        }

        public static Event toEntity(EventCreateRequest request) {
                if (request == null)
                        return null;

                Event event = Event.builder()
                                .name(request.getName())
                                .introduction(request.getIntroduction())
                                .content(request.getContent())
                                .startDate(request.getStartDate())
                                .endDate(request.getEndDate())
                                .startTime(request.getStartTime())
                                .endTime(request.getEndTime())
                                .status(EventStatus.PENDING)
                                .build();
                return event;
        }
}