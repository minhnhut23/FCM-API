package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.responses.ClubRoleResponse;
import com.project.fcm.club_service.models.ClubRole;

import java.util.List;
import java.util.UUID;

public interface ClubRoleService {

    List<ClubRole> getAllRoles();

    ClubRole getRoleById(UUID id);

    // ClubRole createRole(ClubRoleResponse dto);

    // ClubRole updateRole(UUID id, ClubRoleResponse dto);

    // void deleteRole(UUID id);
}
