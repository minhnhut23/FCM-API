package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.responses.ClubRoleResponse;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.services.ClubRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClubRoleServiceImplement implements ClubRoleService {

    private final ClubRoleRepository clubRoleRepository;

    @Override
    public List<ClubRoleResponse> getAllRoles() {
        return clubRoleRepository.findAll()
                .stream()
                .map(role -> ClubRoleResponse.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .createdAt(role.getCreatedAt())
                        .updatedAt(role.getUpdatedAt())
                        .build())
                .toList();
    }

    @Override
    public ClubRoleResponse getRoleById(UUID id) {
        ClubRole role = clubRoleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Role not found"));

        return ClubRoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .createdAt(role.getCreatedAt())
                .updatedAt(role.getUpdatedAt())
                .build();
    }
}
