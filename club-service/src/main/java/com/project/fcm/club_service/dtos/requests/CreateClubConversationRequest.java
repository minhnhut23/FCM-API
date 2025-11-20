package com.project.fcm.club_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
public class CreateClubConversationRequest {
    private String conversationName;
    private String imageUrl;
    private String type;
    private List<UUID> users;
}
