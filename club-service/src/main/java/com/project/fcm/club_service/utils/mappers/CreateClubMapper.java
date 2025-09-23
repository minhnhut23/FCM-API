package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.models.CreateClubForm;
import com.project.fcm.club_service.models.FileAttachment;
import com.project.fcm.club_service.models.User;
import com.project.fcm.club_service.models.enums.CreateClubStatus;

import java.util.List;
import java.util.stream.Collectors;

public class CreateClubMapper {

    public static CreateClubForm fromRequest(CreateClubRequest request, User founder, List<FileAttachment> files) {
        CreateClubForm form = CreateClubForm.builder()
                .name(request.getName())
                .introduction(request.getIntroduction())
                .status(CreateClubStatus.PENDING)
                .founder(founder)
                .build();

        if (files != null) {
            form.getFileAttachments().addAll(files);
        }
        return form;
    }

    public static CreateClubResponse toResponse(CreateClubForm form) {
        return CreateClubResponse.builder()
                .id(form.getId())
                .name(form.getName())
                .introduction(form.getIntroduction())
                .status(form.getStatus().name())
                .founderId(form.getFounder() != null ? form.getFounder().getId() : null)
                .fileUrls(form.getFileAttachments().stream()
                        .map(FileAttachment::getFilePath)
                        .collect(Collectors.toList()))
                .build();
    }
}
