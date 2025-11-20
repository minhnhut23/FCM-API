package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.LeaveClubFormResponse;
import com.project.fcm.club_service.models.LeaveClubForm;

public class LeaveClubFormMapper {

    public static LeaveClubFormResponse toResponse(LeaveClubForm form) {
        LeaveClubFormResponse response = new LeaveClubFormResponse();
        response.setId(form.getId());
        response.setMemberId(form.getMember().getId());
        response.setClubId(form.getMember().getClub().getId());
        response.setReason(form.getReason());
        response.setStatus(form.getStatus());
        response.setProcessedBy(form.getProcessedBy());
        response.setCreatedAt(form.getCreatedAt());
        response.setUpdatedAt(form.getUpdatedAt());
        return response;
    }
}
