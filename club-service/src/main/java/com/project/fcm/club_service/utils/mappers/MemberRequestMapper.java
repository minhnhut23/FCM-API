package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.MemberRequestResponse;
import com.project.fcm.club_service.models.MemberRequest;

public class MemberRequestMapper {

    public static MemberRequestResponse toResponse(MemberRequest request) {
        if (request == null)
            return null;

        return MemberRequestResponse.builder()
                .id(request.getId())
                .clubId(request.getClub() != null ? request.getClub().getId() : null)
                .userId(request.getUserId())
                .type(request.getType() != null ? request.getType().name() : null)
                .status(request.getStatus() != null ? request.getStatus().name() : null)
                .reason(request.getReason())
                .processedBy(request.getProcessedBy())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }

}
