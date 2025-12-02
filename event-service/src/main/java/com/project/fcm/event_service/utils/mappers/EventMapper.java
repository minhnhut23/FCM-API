package com.project.fcm.event_service.utils.mappers;

import com.project.fcm.event_service.dtos.requests.EventCreateRequest;
import com.project.fcm.event_service.dtos.responses.*;
import com.project.fcm.event_service.models.*;
import com.project.fcm.event_service.models.enums.EventStatus;

import java.util.List;
import java.util.stream.Collectors;

public final class EventMapper {
        private EventMapper() {
        }

        public static EventResponse toDetailResponse(Event event) {
                if (event == null)
                        return null;

                EventPlanResponse plan = null;
                if (event.getPlan() != null) {
                        plan = EventPlanResponse.builder()
                                        .plan(event.getPlan().getPlan())
                                        .reason(event.getPlan().getReason())
                                        .budget(event.getPlan().getBudget())
                                        .fileUrl(event.getPlan().getFileUrl())
                                        .build();
                }

                List<EventImageResponse> images = event.getImages().stream()
                                .map(img -> EventImageResponse.builder()
                                                .id(img.getId())
                                                .imageUrl(img.getImageUrl())
                                                .build())
                                .collect(Collectors.toList());

                // organizers, locations map tương tự nếu cần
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
                                .plan(plan)
                                .images(images)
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
                                .createdBy(request.getCreatedBy())
                                .status(EventStatus.PENDING)
                                .build();
        }
}
