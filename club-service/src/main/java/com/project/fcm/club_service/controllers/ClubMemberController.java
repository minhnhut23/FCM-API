package com.project.fcm.club_service.controllers;

import com.project.fcm.club_service.dtos.responses.ClubMemberResponse;
import com.project.fcm.club_service.services.StudentClubService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student-clubs")
@RequiredArgsConstructor
public class ClubMemberController {

    private final StudentClubService studentClubService;

    @GetMapping("/club/{clubId}")
    public List<ClubMemberResponse> getMembersByClubId(@PathVariable UUID clubId) {
        return studentClubService.getMembersByClubId(clubId);
    }
}
