package com.project.fcm.post_service.utils.mappers;

import com.project.fcm.post_service.clients.ClubClient;
import com.project.fcm.post_service.dtos.responses.PostResponse;
import com.project.fcm.post_service.models.Post;

import java.util.UUID;

public class PostMapper {

    private ClubClient clubClient;

    public static PostResponse toResponse(Post post) {
        PostResponse res = new PostResponse();
        res.setPostId(post.getId());
        res.setContent(post.getContent());
        res.setCreatedAt(post.getCreatedAt());

        if (post.getAdmin() != null) {
            System.out.println("========================" + post.getAdmin().getUserId());
            res.setUserId(post.getAdmin().getUserId());
        } else if (post.getClub() != null) {
            res.setClubId(post.getClub().getClubId());
        }

        return res;
    }
}
