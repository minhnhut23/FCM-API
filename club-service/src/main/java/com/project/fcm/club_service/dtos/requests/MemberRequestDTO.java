package com.project.fcm.club_service.dtos.requests;

import java.util.UUID;

import com.project.fcm.club_service.models.enums.MemberRequestType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MemberRequestDTO {
    private UUID clubId;
    private MemberRequestType type;
    private String reason;
}
