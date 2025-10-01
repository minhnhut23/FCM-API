package com.project.fcm.event_service.utils.mappers;

import com.project.fcm.event_service.dtos.requests.EventImageRequest;
import com.project.fcm.event_service.dtos.requests.EventRequest;
import com.project.fcm.event_service.dtos.responses.EventImageResponse;
import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.EventImage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class EventMapper {

    private EventMapper() {
    }

    public static EventResponse toResponse(Event e) {
        if (e == null)
            return null;

        List<EventImageResponse> images = e.getImages() == null
                ? Collections.emptyList() // true
                : e.getImages().stream() // false
                        .map(img -> EventImageResponse.builder()
                                .id(img.getId())
                                .imageUrl(img.getImageUrl())
                                .build())
                        .collect(Collectors.toList());

        return EventResponse.builder()
                .id(e.getId())
                .name(e.getName())
                .introduction(e.getIntroduction())
                .content(e.getContent())
                .location(e.getLocation())
                .startAt(e.getStartAt())
                .endAt(e.getEndAt())
                .status(e.getStatus())
                .clubId(e.getClubId())
                .images(images)
                .build();
    }

    public static Event toEntity(EventRequest req) {
        if (req == null)
            return null;

        Event event = Event.builder()
                .name(req.getName())
                .introduction(req.getIntroduction())
                .content(req.getContent())
                .location(req.getLocation())
                .startAt(req.getStartAt())
                .endAt(req.getEndAt())
                .status(req.getStatus())
                .clubId(req.getClubId())
                .images(new ArrayList<>())
                .build();

        if (req.getImages() != null) {
            for (EventImageRequest imgReq : req.getImages()) {
                EventImage img = EventImage.builder()
                        .imageUrl(imgReq.getImageUrl())
                        .build();
                event.addImage(img);
            }
        }
        return event;
    }

    public static void updateEntityFromRequest(Event event, EventRequest req) {
        if (event == null || req == null)
            return;

        event.setName(req.getName());
        event.setIntroduction(req.getIntroduction());
        event.setContent(req.getContent());
        event.setLocation(req.getLocation());
        event.setStartAt(req.getStartAt());
        event.setEndAt(req.getEndAt());
        event.setStatus(req.getStatus());
        event.setClubId(req.getClubId());

        // clear old images
        List<EventImage> old = new ArrayList<>(event.getImages());
        for (EventImage oldImg : old) {
            event.removeImage(oldImg);
        }

        // add new images
        if (req.getImages() != null) {
            for (EventImageRequest newImg : req.getImages()) {
                EventImage img = EventImage.builder()
                        .imageUrl(newImg.getImageUrl())
                        .build();
                event.addImage(img);
            }
        }
    }
}
