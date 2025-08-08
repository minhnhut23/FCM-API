package com.project.fcm.club_service.dtos.responses;

import lombok.Data;

import java.util.UUID;

import com.project.fcm.club_service.models.enums.MemberStatus;

@Data
public class MemberResponse {
    private UUID id;
    private String name;
    private String code;
    private String email;
    private MemberStatus status;
    private String roleName;
}
