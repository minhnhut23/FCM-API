package com.project.fcm.post_service.utils.mappers;

import com.project.fcm.post_service.dtos.responses.PostResponse;
import com.project.fcm.post_service.dtos.responses.UserEmojiResponse;
import com.project.fcm.post_service.models.Post;
import com.project.fcm.post_service.models.PostImage;

import java.util.ArrayList;
import java.util.List;


public class PostMapper {

    public static PostResponse toResponse(Post post) {
        PostResponse res = new PostResponse();
        res.setPostId(post.getId());
        res.setContent(post.getContent());
        res.setCreatedAt(post.getCreatedAt());

        if (post.getAdmin() != null) {
            res.setUserId(post.getAdmin().getUserId());
        } else if (post.getClub() != null) {
            System.out.println("PostMapper - toResponse: Fetching club details for clubId " + post.getClub().getClubId()
                    + " & User_id" + post.getClub().getUserId());
            res.setUserId(post.getClub().getUserId());
            res.setClubId(post.getClub().getClubId());
        }

        if (post.getImages() != null) {
            res.setImagesUrl(
                    post.getImages()
                            .stream()
                            .map(PostImage::getUrl)
                            .toList());
        }

        if (post.getInteractions() != null) {
            List<UserEmojiResponse> reactionDtos = post.getInteractions().stream()
                    .map(react -> new UserEmojiResponse(
                            react.getUserId(),
                            react.getEmoji().getId()
                    ))
                    .toList();

            res.setReactions(reactionDtos);
            res.setTotalReactions(reactionDtos.size());
        } else {
            res.setReactions(new ArrayList<>());
            res.setTotalReactions(0);
        }

        return res;
    }
}
