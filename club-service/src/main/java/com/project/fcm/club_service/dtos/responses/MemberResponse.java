package com.project.fcm.club_service.dtos.responses;

import lombok.Data;

import java.util.UUID;

@Data
public class MemberResponse {
    private UUID id;
    private String name;
    private String code;
    private String email;
    private String roleName;
}
