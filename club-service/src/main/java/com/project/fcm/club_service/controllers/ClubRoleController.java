package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.responses.ClubRoleResponse;
import com.project.fcm.club_service.services.ClubRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clubs/roles")
@RequiredArgsConstructor
public class ClubRoleController {

    private final ClubRoleService clubRoleService;

    @GetMapping
    public ResponseEntity<List<ClubRoleResponse>> getAllRoles() {
        return ResponseEntity.ok(clubRoleService.getAllRoles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClubRoleResponse> getRoleById(@PathVariable UUID id) {
        return ResponseEntity.ok(clubRoleService.getRoleById(id));
    }
}
