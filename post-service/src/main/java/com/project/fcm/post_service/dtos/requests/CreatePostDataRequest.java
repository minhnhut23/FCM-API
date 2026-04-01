package com.project.fcm.post_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostDataRequest {
    private String content;
    private String clubName;
    private String email;
    private List<CreateCommentDataRequest> comments;
    private List<CreatePostInteractionDataRequest> interactions;
    private List<String> images;

    public CreatePostDataRequest(String content, String clubName, String email, List<CreatePostInteractionDataRequest> interactions) {
        this.content = content;
        this.clubName = clubName;
        this.email = email;
        this.interactions = interactions;
    }
}
