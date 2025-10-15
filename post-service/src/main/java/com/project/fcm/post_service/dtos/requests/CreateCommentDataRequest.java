package com.project.fcm.post_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateCommentDataRequest {
    private String email;
    private String content;
    private List<CreateCommentDataRequest> replies;

    public CreateCommentDataRequest(String email, String content) {
        this.email = email;
        this.content = content;
    }
}
