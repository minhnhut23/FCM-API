package com.project.fcm.post_service.services.impls;

import com.project.fcm.post_service.clients.ClubClient;
import com.project.fcm.post_service.dtos.requests.CreatePostRequest;
import com.project.fcm.post_service.dtos.requests.UpdatePostRequest;
import com.project.fcm.post_service.dtos.responses.ClubFollowResponse;
import com.project.fcm.post_service.dtos.responses.MemberResponse;
import com.project.fcm.post_service.dtos.responses.PostResponse;
import com.project.fcm.post_service.messaging.NotificationSender;
import com.project.fcm.post_service.models.Post;
import com.project.fcm.post_service.models.PostAdmin;
import com.project.fcm.post_service.models.PostClub;
import com.project.fcm.post_service.repositories.PostAdminRepository;
import com.project.fcm.post_service.repositories.PostClubRepository;
import com.project.fcm.post_service.repositories.PostRepository;
import com.project.fcm.post_service.services.PostService;
import com.project.fcm.post_service.utils.mappers.PostMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostServiceImplement implements PostService {

    private final PostRepository postRepository;
    private final PostAdminRepository postAdminRepository;
    private final PostClubRepository postClubRepository;
    private final ClubClient clubClient;
    private final NotificationSender notificationSender;



    @Override
    public PostResponse createPost(CreatePostRequest request, UUID userId, String role) {

        Post post = new Post();

        if (request.getContent() == null) {
            throw new RuntimeException("Content can not be null!");
        }

        post.setContent(request.getContent());
        postRepository.save(post);

        if (request.getClubId() != null &&  "ROLE_STUDENT".equalsIgnoreCase(role)) {
            MemberResponse member = clubClient.getMemberByUserAndClub(
                    request.getClubId(), userId
            );

            if (member != null
                    && "ACTIVE".equalsIgnoreCase(member.getStatus())
                    && (
                    "president".equalsIgnoreCase(member.getRoleName()) ||
                            "vice_president".equalsIgnoreCase(member.getRoleName())
            )) {
                post.setContent(request.getContent());
                PostClub postClub = new PostClub();
                postClub.setUserId(member.getUserId());
                postClub.setClubId(member.getClubId());
                postClub.setPost(post);
                postClubRepository.save(postClub);
                post.setClub(postClub);

                List<ClubFollowResponse> followers = clubClient.getClubFollower(member.getClubId());

                if (!followers.isEmpty()) {
                    followers.forEach(follower -> {
                        notificationSender.sendNotification(
                                follower.getUserId(),
                                "Club post new post",
                                ""
                        );
                    });
                }

            }
        } else if ("ROLE_ADMIN".equalsIgnoreCase(role)) {
            PostAdmin postAdmin = new PostAdmin();
            postAdmin.setUserId(userId);
            postAdmin.setPost(post);
            postAdminRepository.save(postAdmin);
            post.setAdmin(postAdmin);
        }


        return PostMapper.toResponse(post);
    }

    @Override
    public PostResponse getPostById(UUID postId) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        return PostMapper
                .toResponse(post);
    }

    @Override
    public Page<PostResponse> getAllPost(int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Post> posts = postRepository.findAllByOrderByCreatedAtDesc(pageable);

        List<PostResponse> postResponseList = posts.getContent()
                .stream()
                .filter(Objects::nonNull)
                .map(PostMapper::toResponse)
                .toList();

        return new PageImpl<>(postResponseList, pageable, posts.getTotalElements());
    }

    @Override
    public Page<PostResponse> getPostsByClubId(UUID clubId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Post> posts = postRepository.findByClub_ClubIdOrderByCreatedAtDesc(clubId, pageable);

        List<PostResponse> postResponseList = posts.getContent()
                .stream()
                .filter(Objects::nonNull)
                .map(PostMapper::toResponse)
                .toList();

        return new PageImpl<>(postResponseList, pageable, posts.getTotalElements());
    }

    @Override
    public Page<PostResponse> getPostByAdmin(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Post> posts = postRepository.findByAdminIsNotNullOrderByCreatedAtDesc(pageable);

        List<PostResponse> postResponseList = posts.getContent()
                .stream()
                .filter(Objects::nonNull)
                .map(PostMapper::toResponse)
                .toList();

        return new PageImpl<>(postResponseList, pageable, posts.getTotalElements());
    }

    @Override
    public PostResponse updatePost(UpdatePostRequest request, UUID userId) {

        Post post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new RuntimeException("Post not found"));


        if (post.getAdmin() != null) {
            if (!post.getAdmin().getUserId().equals(userId)) {
                throw new RuntimeException("You cannot edit this post");
            }
        } else if (post.getClub() != null) {
            if (!post.getClub().getUserId().equals(userId)) {
                throw new RuntimeException("You cannot edit this post");
            }
        }

        post.setContent(request.getContent());

        post = postRepository.save(post);

        return PostMapper.toResponse(post);
    }

}
