package com.project.fcm.club_service.dtos.responses;

import com.project.fcm.club_service.models.enums.CreateClubStatus;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class CreateClubResponse {
    private UUID id;
    private String name;
    private String introduction;
    private String infoFileUrl;
    private String avatarUrl;
    private String backgroundUrl;
    private CreateClubStatus status;
    private UUID founderId;
    private String founderName;
}
