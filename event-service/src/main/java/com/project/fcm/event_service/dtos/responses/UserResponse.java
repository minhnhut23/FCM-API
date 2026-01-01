package com.project.fcm.event_service.dtos.responses;

import lombok.Data;
import java.util.UUID;

@Data
public class UserResponse {

    private UUID id;
    private String name;
    private String code;
    private String avatarURL;
}
