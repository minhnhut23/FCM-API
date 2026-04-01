package com.project.fcm.event_service.services.impls;

import com.project.fcm.event_service.clients.ClubClient;
import com.project.fcm.event_service.dtos.responses.EventOrganizerResponse;
import com.project.fcm.event_service.utils.mappers.EventOrganizerMapper;
import com.project.fcm.event_service.models.EventOrganizer;
import com.project.fcm.event_service.models.enums.OrganizerStatus;
import com.project.fcm.event_service.models.enums.OrganizerType;
import com.project.fcm.event_service.repositories.EventOrganizerRepository;
import com.project.fcm.event_service.services.EventOrganizerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class EventOrganizerServiceImplement implements EventOrganizerService {

    private final EventOrganizerRepository eventOrganizerRepository;
    private final ClubClient clubClient;

    // ================== GET REQUESTS ==================
    @Override
    public List<EventOrganizerResponse> getOrganizerRequests() {

        List<UUID> presidentClubIds = clubClient.getPresidentClubIds();

        if (presidentClubIds.isEmpty()) {
            return List.of();
        }

        return eventOrganizerRepository
                .findByClubIdIn(presidentClubIds)
                .stream()
                .filter(eo -> eo.getOrganizerType() != OrganizerType.MAIN)
                .sorted(Comparator.comparing(
                        (EventOrganizer eo) -> eo.getStatus() != OrganizerStatus.INVITED))
                .map(EventOrganizerMapper::toResponse)
                .toList();
    }

    // ================== ACCEPT ==================
    @Override
    public EventOrganizerResponse acceptOrganizer(UUID organizerId) {

        EventOrganizer organizer = getAuthorizedOrganizer(organizerId);
        organizer.setStatus(OrganizerStatus.JOINED);
        eventOrganizerRepository.save(organizer);
        return EventOrganizerMapper.toResponse(organizer);
    }

    // ================== REJECT ==================
    @Override
    public EventOrganizerResponse rejectOrganizer(UUID organizerId) {

        EventOrganizer organizer = getAuthorizedOrganizer(organizerId);
        organizer.setStatus(OrganizerStatus.DECLINED);
        eventOrganizerRepository.save(organizer);
        return EventOrganizerMapper.toResponse(organizer);
    }

    private EventOrganizer getAuthorizedOrganizer(UUID organizerId) {
        EventOrganizer organizer = eventOrganizerRepository.findById(organizerId)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));

        List<UUID> managedClubIds = clubClient.getManagedClubIds();
        List<UUID> presidentClubIds = clubClient.getPresidentClubIds();

        boolean hasPermission = managedClubIds.contains(organizer.getClubId()) ||
                presidentClubIds.contains(organizer.getClubId());

        if (!hasPermission) {
            throw new RuntimeException("You are not authorized to modify this organizer");
        }

        return organizer;
    }

}
