package com.project.fcm.event_service.utils.mappers;

import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.*;
import com.project.fcm.event_service.models.*;
import com.project.fcm.event_service.models.enums.EventStatus;
import com.project.fcm.event_service.models.enums.EventType;
import com.project.fcm.event_service.search.EventSearchDocument;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public final class EventMapper {
        public static EventResponse toResponseFromSearchDocument(EventSearchDocument e) {
                if (e == null)
                        return null;

                return EventResponse.builder()
                                .id(e.getId() != null ? UUID.fromString(e.getId()) : null)
                                .name(e.getName())
                                .introduction(e.getIntroduction())
                                .content(e.getContent())
                                .startDate(e.getStartDate())
                                .endDate(e.getEndDate())
                                .status(e.getStatus())
                                .createdBy(e.getCreatedBy() != null ? UUID.fromString(e.getCreatedBy()) : null)
                                .eventType(e.getEventType())
                                .budget(e.getBudget())
                                .plan(e.getPlan())
                                .location(e.getLocation())
                                .signatureUrl(e.getSignatureUrl())
                                .images(e.getImages())
                                .organizers(e.getOrganizers()) // đã là EventOrganizerResponse
                                .note(e.getNote())
                                .build();
        }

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

        public static EventSearchDocument toSearchDocument(Event e) {
                if (e == null)
                        return null;

                EventSearchDocument doc = new EventSearchDocument();
                doc.setId(e.getId().toString());
                doc.setName(e.getName());
                doc.setIntroduction(e.getIntroduction());
                doc.setContent(e.getContent());
                doc.setStartDate(e.getStartDate());
                doc.setEndDate(e.getEndDate());

                doc.setStatus(e.getStatus() != null ? e.getStatus().name() : null);
                doc.setCreatedBy(e.getCreatedBy() != null ? e.getCreatedBy().toString() : null);
                doc.setEventType(e.getEventType() != null ? e.getEventType().name() : null);
                doc.setBudget(e.getBudget());
                doc.setPlan(e.getPlan());
                doc.setLocation(e.getLocation());
                doc.setSignatureUrl(e.getSignatureUrl());
                doc.setImages(e.getImages().stream().map(EventImage::getImageUrl).toList());
                doc.setOrganizers(e.getOrganizers().stream()
                                .map(EventMapper::toOrganizerResponse)
                                .toList());
                doc.setNote(e.getNote());
                return doc;
        }

}
