package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.LeaveClubFormResponse;
import com.project.fcm.club_service.models.LeaveClubForm;

public class LeaveClubFormMapper {
    public static LeaveClubFormResponse toResponse(LeaveClubForm entity) {
        LeaveClubFormResponse res = new LeaveClubFormResponse();
        res.setId(entity.getId());
        res.setStudentClubId(entity.getStudentClub().getId());
        res.setReason(entity.getReason());
        res.setStatus(entity.getStatus());
        res.setCreatedAt(entity.getCreatedAt());
        res.setUpdatedAt(entity.getUpdatedAt());
        res.setUpdatedBy(entity.getUpdatedBy());
        return res;
    }
}
