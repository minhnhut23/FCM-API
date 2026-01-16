package com.project.fcm.event_service.configs;

import com.project.fcm.event_service.clients.ClubClient;
import com.project.fcm.event_service.clients.UserClient;
import com.project.fcm.event_service.dtos.responses.ClubResponse;
import com.project.fcm.event_service.dtos.responses.PageDto;
import com.project.fcm.event_service.dtos.responses.UserResponse;
import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.EventImage;
import com.project.fcm.event_service.models.EventOrganizer;
import com.project.fcm.event_service.models.EventParticipant;
import com.project.fcm.event_service.models.enums.ParticipantStatus;
import com.project.fcm.event_service.repositories.EventParticipantRepository;
import com.project.fcm.event_service.repositories.EventRepository;
import com.project.fcm.event_service.seed.EventData;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@RequiredArgsConstructor
public class EventDataInitializer {

    private final ClubClient clubClient;
    private final UserClient userClient;
    private final EventParticipantRepository eventParticipantRepository;

    @Bean
    CommandLineRunner init(EventRepository eventRepository) {
        return args -> seedData(eventRepository);
    }

    @Transactional
    public void seedData(EventRepository eventRepository) {
        System.out.println("=== INIT EVENTS ===");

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

            /* ================= ORGANIZERS ================= */
            sample.getOrganizers().forEach(o -> {
                try {
                    ClubResponse club = clubClient.getClubByName(o.getClubName());

                    if (club == null || club.getId() == null) {
                        System.err.println("Club not found: " + o.getClubName());
                        return;
                    }

                    EventOrganizer organizer = EventOrganizer.builder()
                            .event(event)
                            .clubId(club.getId())
                            .organizerType(o.getType())
                            .status(o.getStatus())
                            .build();

                    event.addOrganizer(organizer);

                } catch (Exception e) {
                    System.err.println(
                            "Error resolving club '" + o.getClubName() + "': " + e.getMessage());
                }
            });

            /* ================= IMAGES ================= */
            sample.getImages().forEach(img -> {
                EventImage image = EventImage.builder()
                        .event(event)
                        .imageUrl(img.getUrl())
                        .build();
                event.addImage(image);
            });

            eventRepository.save(event);
            System.out.println("✔ Created event: " + event.getName());

            /* ================= PARTICIPANTS ================= */
            seedParticipants(event);
        });

        System.out.println("=== SAMPLE EVENT INIT DONE ===");
    }

    private void seedParticipants(Event event) {
        PageDto<UserResponse> page = userClient.getAllUsers(0, 20, "student");

        if (page == null || page.getContent() == null) {
            return;
        }

        page.getContent().forEach(u -> {
            if (eventParticipantRepository.existsByEventAndUserId(event, u.getId())) {
                return;
            }

            EventParticipant participant = EventParticipant.builder()
                    .event(event)
                    .userId(u.getId())
                    .status(ParticipantStatus.JOINED)
                    .joinedAt(LocalDateTime.now().minusDays(1))
                    .build();

            eventParticipantRepository.save(participant);
        });
    }
}
