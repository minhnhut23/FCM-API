package com.project.fcm.post_service.seed;

import com.project.fcm.post_service.dtos.requests.CreateCommentDataRequest;
import com.project.fcm.post_service.dtos.requests.CreateCommentRequest;
import com.project.fcm.post_service.dtos.requests.CreatePostDataRequest;
import com.project.fcm.post_service.dtos.requests.CreatePostInteractionDataRequest;

import java.util.List;

public class PostData {
    public static List<CreatePostDataRequest> samplePost(){
        return List.of(
                new CreatePostDataRequest(
                        "",
                        "",
                        "",
                        List.of(
                                new CreateCommentDataRequest(
                                        "",
                                        ""
                                ),
                                new CreateCommentDataRequest(
                                        "",
                                        "",
                                        List.of(
                                                new CreateCommentDataRequest(
                                                        "",
                                                        ""
                                                )
                                        )
                                )
                        ),
                        List.of(
                                new CreatePostInteractionDataRequest(
                                        "",
                                        ""
                                )
                        )
                )
        );
    }
}
