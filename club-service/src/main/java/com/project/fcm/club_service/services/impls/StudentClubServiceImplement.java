package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.responses.ClubMemberResponse;
import com.project.fcm.club_service.models.StudentClub;
import com.project.fcm.club_service.repositories.StudentClubRepository;
import com.project.fcm.club_service.services.StudentClubService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentClubServiceImplement implements StudentClubService {

    private final StudentClubRepository studentClubRepository;

    @Override
public List<ClubMemberResponse> getMembersByClubId(UUID clubId) {
    List<StudentClub> members = studentClubRepository.findAllByClubId(clubId);
    return members.stream().map(sc -> {
        ClubMemberResponse dto = new ClubMemberResponse();
        dto.setId(sc.getUser().getId());
        dto.setName(sc.getUser().getName());
        dto.setCode(sc.getUser().getCode());
        dto.setEmail(sc.getUser().getEmail());
        dto.setRoleName(sc.getRole() != null ? sc.getRole().getName() : null);
        return dto;
    }).collect(Collectors.toList());
}

}
