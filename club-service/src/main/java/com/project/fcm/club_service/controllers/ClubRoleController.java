package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.responses.ClubRoleResponse;
import com.project.fcm.club_service.services.ClubRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clubs/clubroles")
@RequiredArgsConstructor
public class ClubRoleController {

    private final ClubRoleService clubRoleService;

    @GetMapping("/basic")
    public ResponseEntity<List<ClubRoleResponse>> getBasicRoles() {
        return ResponseEntity.ok(clubRoleService.getBasicRoles());
    }

    @GetMapping("/{clubId}")
    public ResponseEntity<List<ClubRoleResponse>> getRolesByClub(@PathVariable UUID clubId) {
        return ResponseEntity.ok(clubRoleService.getRolesByClub(clubId));
    }

    @GetMapping("/role/{id}")
    public ResponseEntity<ClubRoleResponse> getRoleById(@PathVariable UUID id) {
        return ResponseEntity.ok(clubRoleService.getRoleById(id));
    }
}
