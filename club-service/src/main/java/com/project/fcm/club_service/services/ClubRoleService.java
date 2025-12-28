package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.responses.ClubRoleResponse;

import java.util.List;
import java.util.UUID;

public interface ClubRoleService {

    List<ClubRoleResponse> getRolesByClub(UUID clubId);

    ClubRoleResponse getRoleById(UUID id);

    List<ClubRoleResponse> getBasicRoles();
}
