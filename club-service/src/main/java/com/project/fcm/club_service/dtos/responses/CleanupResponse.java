package com.project.fcm.club_service.dtos.responses;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CleanupResponse {
    private String message;
    private int removedCount;
    private String clubName;
    private List<String> removedMembers;
}
