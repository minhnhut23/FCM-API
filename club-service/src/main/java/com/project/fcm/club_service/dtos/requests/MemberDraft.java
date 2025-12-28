package com.project.fcm.club_service.dtos.requests;

import lombok.Data;
import java.util.UUID;

@Data
public class MemberDraft {
    private UUID userId;
    private UUID roleId;
}
