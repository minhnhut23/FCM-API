package com.project.fcm.club_service.services;

import com.project.fcm.club_service.models.ClubRole;

import java.util.List;
import java.util.UUID;

public interface ClubRoleService {

    List<ClubRole> getAllRoles();

    ClubRole getRoleById(UUID id);

}