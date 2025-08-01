package com.project.fcm.club_service.dtos.requests;

import com.project.fcm.club_service.models.enums.ClubStatus;
import lombok.Data;

@Data
public class ClubRequest {

    private String name;

    private String introduction;

    private ClubStatus status;

    private int numberOfMember;

    private String avatarURL;

    private String backgroundURL;
}
