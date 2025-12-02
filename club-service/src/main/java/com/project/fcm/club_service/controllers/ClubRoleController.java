package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.responses.ClubRoleResponse;
import com.project.fcm.club_service.models.ClubRole;
import com.project.fcm.club_service.services.ClubRoleService;
import com.project.fcm.club_service.utils.mappers.ClubRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/clubs/roles")
@RequiredArgsConstructor
public class ClubRoleController {

    private final ClubRoleService clubRoleService;

    @GetMapping
    public ResponseEntity<List<ClubRoleResponse>> getAllRoles() {
        List<ClubRoleResponse> roles = clubRoleService.getAllRoles().stream()
                .map(ClubRoleMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClubRoleResponse> getRoleById(@PathVariable UUID id) {
        ClubRole role = clubRoleService.getRoleById(id);
        return ResponseEntity.ok(ClubRoleMapper.toResponse(role));
    }

}