package com.project.fcm.club_service.services.impls;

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
    public List<ClubRole> getAllRoles() {
        return clubRoleRepository.findAll();
    }

    @Override
    public ClubRole getRoleById(UUID id) {
        return clubRoleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Role not found"));
    }

}