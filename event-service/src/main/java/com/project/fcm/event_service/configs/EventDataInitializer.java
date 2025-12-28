package com.project.fcm.event_service.configs;

import com.project.fcm.event_service.clients.ClubClient;
import com.project.fcm.event_service.dtos.responses.ClubResponse;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.EventImage;
import com.project.fcm.event_service.models.EventOrganizer;
import com.project.fcm.event_service.models.enums.OrganizerStatus;
import com.project.fcm.event_service.models.enums.OrganizerType;
import com.project.fcm.event_service.repositories.EventRepository;
import com.project.fcm.event_service.seed.EventData;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@RequiredArgsConstructor
public class EventDataInitializer {

    private final ClubClient clientNoAuth;

    @Bean
    CommandLineRunner init(EventRepository eventRepository) {
        return args -> seedData(eventRepository);
    }

    @Transactional
    public void seedData(EventRepository eventRepository) {
        System.out.println("=== INIT EVENTS ===");

        // Seed sampleEvents
        EventData.sampleEvents().forEach(sample -> {
            if (eventRepository.existsByName(sample.getName())) {
                System.out.println("Event existed: " + sample.getName());
                return;
            }

            Event event = Event.builder()
                    .name(sample.getName())
                    .introduction(sample.getIntroduction())
                    .content(sample.getContent())
                    .startDate(sample.getStartDate())
                    .endDate(sample.getEndDate())
                    .startTime(sample.getStartTime())
                    .endTime(sample.getEndTime())
                    .status(sample.getStatus())
                    .createdBy(sample.getCreatedBy())
                    .location(sample.getLocation())
                    .plan(sample.getPlan())
                    .signatureUrl(sample.getSignatureUrl())
                    .build();

            // Organizers
            sample.getOrganizers().forEach(o -> {
                EventOrganizer eo = EventOrganizer.builder()
                        .event(event)
                        .clubId(o.getClubId())
                        .organizerType(o.getType())
                        .status(o.getStatus())
                        .build();
                event.addOrganizer(eo);
            });

            // Images
            sample.getImages().forEach(img -> {
                EventImage ei = EventImage.builder()
                        .event(event)
                        .imageUrl(img.getUrl())
                        .build();
                event.addImage(ei);
            });

            eventRepository.save(event);
            System.out.println("✔ Created event: " + sample.getName());
        });

        // Seed sampleEventsWithClub
        EventData.sampleEventsWithClub().forEach(sample -> {
            if (eventRepository.existsByName(sample.getName())) {
                System.out.println("Event existed: " + sample.getName());
                return;
            }

            Event event = Event.builder()
                    .name(sample.getName())
                    .introduction(sample.getIntroduction())
                    .content(sample.getContent())
                    .startDate(sample.getStartDate())
                    .endDate(sample.getEndDate())
                    .startTime(sample.getStartTime())
                    .endTime(sample.getEndTime())
                    .status(sample.getStatus())
                    .createdBy(sample.getCreatedBy())
                    .location(sample.getLocation())
                    .plan(sample.getPlan())
                    .signatureUrl(sample.getSignatureUrl())
                    .build();

            // Organizers from sample
            sample.getOrganizers().forEach(o -> {
                EventOrganizer eo = EventOrganizer.builder()
                        .event(event)
                        .clubId(o.getClubId())
                        .organizerType(o.getType())
                        .status(o.getStatus())
                        .build();
                event.addOrganizer(eo);
            });

            // Main organizer từ ClubClient
            try {
                ClubResponse club = clientNoAuth.getClubByName(sample.getClubName());
                if (club != null && club.getId() != null) {
                    EventOrganizer eo = EventOrganizer.builder()
                            .event(event)
                            .clubId(club.getId())
                            .organizerType(OrganizerType.MAIN)
                            .status(OrganizerStatus.JOINED)
                            .build();
                    event.addOrganizer(eo);
                } else {
                    System.err.println(" ERROR: Club '" + sample.getClubName()
                            + "' not found or ID is missing. Main organizer skipped.");
                }
            } catch (Exception e) {
                System.err
                        .println("ERROR during ClubClient call for '" + sample.getClubName() + "': " + e.getMessage());
                return;
            }

            // Images
            sample.getImages().forEach(img -> {
                EventImage ei = EventImage.builder()
                        .event(event)
                        .imageUrl(img.getUrl())
                        .build();
                event.addImage(ei);
            });

            eventRepository.save(event);
            System.out.println("✔ Created event: " + sample.getName());
        });

        System.out.println("=== SAMPLE EVENT INIT DONE ===");
    }
}
