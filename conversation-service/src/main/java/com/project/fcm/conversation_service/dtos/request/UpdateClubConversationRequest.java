package com.project.fcm.conversation_service.dtos.request;

import lombok.Data;

@Data
public class UpdateClubConversationRequest {
    private String clubOldName;
    private String conversationName;
    private String imageUrl;
}
