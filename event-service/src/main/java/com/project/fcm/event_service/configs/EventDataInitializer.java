package com.project.fcm.event_service.configs;

import com.project.fcm.event_service.clients.ClubClient;
import com.project.fcm.event_service.dtos.responses.ClubResponse;
import com.project.fcm.event_service.models.*;
import com.project.fcm.event_service.models.enums.OrganizerStatus;
import com.project.fcm.event_service.models.enums.OrganizerType;
import com.project.fcm.event_service.repositories.EventRepository;
import com.project.fcm.event_service.repositories.LocationRepository;
import com.project.fcm.event_service.seed.EventData;
import com.project.fcm.event_service.seed.LocationData;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Configuration
@RequiredArgsConstructor
public class EventDataInitializer {

    private final ClubClient clientNoAuth;

    @Bean
    CommandLineRunner init(EventRepository eventRepository, LocationRepository locationRepository) {
        return args -> seedData(eventRepository, locationRepository);
    }

    @Transactional
    public void seedData(EventRepository eventRepository, LocationRepository locationRepository) {
        System.out.println("=== INIT LOCATIONS ===");

        // Seed locations nếu chưa có
        List<Location> locations;
        if (locationRepository.count() == 0) {
            locations = LocationData.generateLocations();
            locationRepository.saveAll(locations);
            System.out.println("✔ Created " + locations.size() + " locations");
        } else {
            locations = locationRepository.findAll();
        }

        System.out.println("=== INIT EVENTS ===");

        Random random = new Random();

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

            // Locations → random từ danh sách đã seed
            sample.getLocations().forEach(l -> {
                Location randomLoc = locations.get(random.nextInt(locations.size()));

                EventLocation el = EventLocation.builder()
                        .event(event)
                        .location(randomLoc)
                        .date(l.getDate())
                        .startTime(l.getStart())
                        .endTime(l.getEnd())
                        .note(l.getNote())
                        .build();

                randomLoc.addEventRoom(el);
                event.addEventRoom(el);
            });

            eventRepository.save(event);
            System.out.println("✔ Created event: " + sample.getName());
        });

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

            // Locations → random từ danh sách đã seed
            sample.getLocations().forEach(l -> {
                Location randomLoc = locations.get(random.nextInt(locations.size()));

                EventLocation el = EventLocation.builder()
                        .event(event)
                        .location(randomLoc)
                        .date(l.getDate())
                        .startTime(l.getStart())
                        .endTime(l.getEnd())
                        .note(l.getNote())
                        .build();

                // randomLoc.addEventRoom(el);
                event.addEventRoom(el);
            });

            eventRepository.save(event);
            System.out.println("✔ Created event: " + sample.getName());
        });

        System.out.println("=== SAMPLE EVENT INIT DONE ===");
    }
}
