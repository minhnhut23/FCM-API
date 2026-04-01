package com.project.fcm.club_service.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class DeleteUserMessage {
    private String clubName;
    private UUID userId;
}
