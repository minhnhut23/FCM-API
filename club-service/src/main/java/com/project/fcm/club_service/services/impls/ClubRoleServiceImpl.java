package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.responses.ClubRoleResponse;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.services.ClubRoleService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClubRoleServiceImpl implements ClubRoleService {

        private final ClubRoleRepository clubRoleRepository;

        @Override
        public List<ClubRoleResponse> getRolesByClub(UUID clubId) {
                return clubRoleRepository.findByClub_Id(clubId).stream()
                                .map(role -> ClubRoleResponse.builder()
                                                .id(role.getId())
                                                .name(role.getName())
                                                .priority(role.getPriority())
                                                .clubId(role.getClub() != null ? role.getClub().getId() : null)
                                                .build())
                                .collect(Collectors.toList());
        }

        @Override
        public ClubRoleResponse getRoleById(UUID id) {
                ClubRole role = clubRoleRepository.findById(id)
                                .orElseThrow(() -> new NoSuchElementException("Club role not found"));

                return ClubRoleResponse.builder()
                                .id(role.getId())
                                .name(role.getName())
                                .priority(role.getPriority())
                                .clubId(role.getClub() != null ? role.getClub().getId() : null)
                                .build();
        }

        @Override
        public List<ClubRoleResponse> getBasicRoles() {
                return clubRoleRepository.findByClubIsNull().stream()
                                .map(role -> ClubRoleResponse.builder()
                                                .id(role.getId())
                                                .name(role.getName())
                                                .priority(role.getPriority())
                                                .clubId(null)
                                                .build())
                                .collect(Collectors.toList());
        }
}
