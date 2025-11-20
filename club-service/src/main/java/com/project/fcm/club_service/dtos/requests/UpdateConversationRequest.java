package com.project.fcm.club_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateConversationRequest {
    private String clubOldName;
    private String conversationName;
    private String imageUrl;
}
