package com.project.fcm.club_service.dtos.requests;

import lombok.Data;

import java.util.UUID;

@Data
public class CreateClubRequest {
    private String name;
    private String introduction;
    private String infoFileUrl;
    private String avatarUrl;
    private String backgroundUrl;
    private UUID founderId;
}
