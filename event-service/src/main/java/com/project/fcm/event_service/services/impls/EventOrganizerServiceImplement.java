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
    public void acceptOrganizer(UUID organizerId) {

        EventOrganizer organizer = getAuthorizedOrganizer(organizerId);
        organizer.setStatus(OrganizerStatus.JOINED);
        eventOrganizerRepository.save(organizer);
    }

    // ================== REJECT ==================
    @Override
    public void rejectOrganizer(UUID organizerId) {

        EventOrganizer organizer = getAuthorizedOrganizer(organizerId);
        organizer.setStatus(OrganizerStatus.DECLINED);
        eventOrganizerRepository.save(organizer);
    }

    // ================== PRIVATE ==================
    private EventOrganizer getAuthorizedOrganizer(UUID organizerId) {

        EventOrganizer organizer = eventOrganizerRepository.findById(organizerId)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));

        // 1. Lấy CLB user là president
        List<UUID> presidentClubIds = clubClient.getPresidentClubIds();

        // 2. Check quyền
        if (!presidentClubIds.contains(organizer.getClubId())) {
            throw new RuntimeException("No permission to handle this organizer");
        }

        // 3. Chỉ xử lý INVITED
        if (organizer.getStatus() != OrganizerStatus.INVITED) {
            throw new RuntimeException("Organizer request already processed");
        }

        return organizer;
    }
}
