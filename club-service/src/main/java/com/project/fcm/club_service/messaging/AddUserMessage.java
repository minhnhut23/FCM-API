package com.project.fcm.club_service.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
public class AddUserMessage {
    private String clubName;
    private UUID userId;
}
