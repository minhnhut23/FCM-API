package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.models.CreateClubForm;
import com.project.fcm.club_service.models.enums.CreateClubStatus;

import java.util.UUID;

public class CreateClubMapper {

    public static CreateClubForm fromRequest(CreateClubRequest request, UUID founder) {
        CreateClubForm form = CreateClubForm.builder()
                .name(request.getName())
                .introduction(request.getIntroduction())
                .status(CreateClubStatus.PENDING)
                .founderId(founder)
                .build();
        return form;
    }

    public static CreateClubResponse toResponse(CreateClubForm form) {
        return CreateClubResponse.builder()
                .id(form.getId())
                .name(form.getName())
                .introduction(form.getIntroduction())
                .status(form.getStatus().name())
                .clubId(form.getClub().getId())
                .build();
    }

}
