package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.responses.ClubRoleResponse;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.repositories.ClubRoleRepository;
import com.project.fcm.club_service.services.ClubRoleService;
import com.project.fcm.club_service.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClubRoleServiceImpl implements ClubRoleService {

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

    // @Override
    // public ClubRole createRole(ClubRoleResponse dto) {
    // checkAdminPermission();

    // if (clubRoleRepository.findByNameIgnoreCase(dto.getName()).isPresent()) {
    // throw new IllegalArgumentException("Role name already exists");
    // }

    // ClubRole role = new ClubRole();
    // role.setName(dto.getName());
    // return clubRoleRepository.save(role);
    // }

    // @Override
    // public ClubRole updateRole(UUID id, ClubRoleResponse dto) {
    // checkAdminPermission();

    // ClubRole role = clubRoleRepository.findById(id)
    // .orElseThrow(() -> new NoSuchElementException("Role not found"));

    // role.setName(dto.getName());
    // return clubRoleRepository.save(role);
    // }

    // @Override
    // public void deleteRole(UUID id) {
    // checkAdminPermission();

    // if (!clubRoleRepository.existsById(id)) {
    // throw new NoSuchElementException("Role not found");
    // }

    // clubRoleRepository.deleteById(id);
    // }
}
