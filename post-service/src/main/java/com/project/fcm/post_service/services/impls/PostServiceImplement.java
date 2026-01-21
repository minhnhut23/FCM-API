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
import com.project.fcm.post_service.models.PostImage;
import com.project.fcm.post_service.repositories.PostAdminRepository;
import com.project.fcm.post_service.repositories.PostClubRepository;
import com.project.fcm.post_service.repositories.PostImageRepository;
import com.project.fcm.post_service.repositories.PostRepository;
import com.project.fcm.post_service.services.CloudinaryService;
import com.project.fcm.post_service.services.PostService;
import com.project.fcm.post_service.utils.mappers.PostMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostServiceImplement implements PostService {

    private final PostRepository postRepository;
    private final PostAdminRepository postAdminRepository;
    private final PostClubRepository postClubRepository;
    private final ClubClient clubClient;
    private final NotificationSender notificationSender;
    private final CloudinaryService cloudinaryService;
    private final PostImageRepository postImageRepository;

    @Override
    @Transactional
    public PostResponse createPost(CreatePostRequest request, UUID userId, String role) {

        Post post = new Post();

        if ((request.getContent() == null || request.getContent().isBlank()) &&
                (request.getImages() == null || request.getImages().isEmpty())) {
            throw new RuntimeException("Content can not be null!");
        }


        if ("ROLE_STUDENT".equalsIgnoreCase(role)) {

            if (request.getClubId() == null) {
                throw new RuntimeException("ClubId is required");
            }

            MemberResponse member = clubClient.getMemberByUserAndClub(
                    request.getClubId(), userId
            );

            boolean isLeader =
                    "President".equalsIgnoreCase(member.getClubRole()) ||
                            "Vice President".equalsIgnoreCase(member.getClubRole());

            if (!"ACTIVE".equalsIgnoreCase(member.getStatus()) || !isLeader) {
                throw new RuntimeException("You are not allowed to post in this club");
            }

            post.setContent(request.getContent());
            post = postRepository.save(post);

            PostClub postClub = new PostClub();
            postClub.setUserId(member.getUserId());
            postClub.setClubId(request.getClubId());
            postClub.setPost(post);
            postClubRepository.save(postClub);
            post.setClub(postClub);

            Post savedPost = post;
            List<ClubFollowResponse> followers = clubClient.getClubFollower(request.getClubId());
            followers.forEach(f ->
                    notificationSender.sendNotification(
                            f.getUserId(),
                            "Your followed club has posted a new update",
                            "/post/" + savedPost.getId()
                    )
            );
        } else if ("ROLE_ADMIN".equalsIgnoreCase(role)) {

            post.setContent(request.getContent());
            post = postRepository.save(post);

            PostAdmin postAdmin = new PostAdmin();
            postAdmin.setUserId(userId);
            postAdmin.setPost(post);
            postAdminRepository.save(postAdmin);
            post.setAdmin(postAdmin);
        } else {
            throw new RuntimeException("Invalid Role!");
        }

        if (request.getImages() != null && !request.getImages().isEmpty()) {
            List<PostImage> imageEntities = new ArrayList<>();

            for (MultipartFile file : request.getImages()) {
                String imageUrl = cloudinaryService.uploadImage(file);

                PostImage img = new PostImage();
                img.setUrl(imageUrl);
                img.setPost(post);

                imageEntities.add(img);
            }

            postImageRepository.saveAll(imageEntities);
            post.setImages(imageEntities);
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

        Page<Post> posts = postRepository.findByIsDeletedFalseOrderByCreatedAtDesc(pageable);

        return posts.map(PostMapper::toResponse);
    }

    @Override
    public Page<PostResponse> getPostsByClubId(UUID clubId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Post> posts = postRepository.findByClub_ClubIdOrderByCreatedAtDesc(clubId, pageable);

        List<PostResponse> postResponseList = posts.getContent()
                .stream()
                .filter(post -> !Boolean.TRUE.equals(post.getIsDeleted()))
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
                .filter(post -> !Boolean.TRUE.equals(post.getIsDeleted()))
                .map(PostMapper::toResponse)
                .toList();

        return new PageImpl<>(postResponseList, pageable, posts.getTotalElements());
    }

    @Override
    @Transactional
    public PostResponse updatePost(UpdatePostRequest request, UUID postId, UUID userId) {

        Post post = postRepository.findById(postId)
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

        try {
            if(request.getImages() == null || request.getImages().isEmpty()) {
                if (post.getImages() != null && !post.getImages().isEmpty()) {
                    for (PostImage oldImg : post.getImages()) {
                        String publicId = cloudinaryService.extractPublicIdFromUrl(oldImg.getUrl());
                        if (publicId != null) {
                            cloudinaryService.deleteImage(publicId);
                        }
                    }

                    post.getImages().clear();
                }
            } else {
                // Xóa ảnh cũ
                if (post.getImages() != null && !post.getImages().isEmpty()) {
                    for (PostImage oldImg : post.getImages()) {
                        String publicId = cloudinaryService.extractPublicIdFromUrl(oldImg.getUrl());
                        if (publicId != null) {
                            cloudinaryService.deleteImage(publicId);
                        }
                    }

                    post.getImages().clear();
                }

                // Upload ảnh mới
                for (MultipartFile file : request.getImages()) {
                    String imageUrl = cloudinaryService.uploadImage(file);

                    PostImage newImg = new PostImage();
                    newImg.setUrl(imageUrl);
                    newImg.setPost(post);

                    post.getImages().add(newImg);
                }
            }

            postRepository.save(post);

        } catch (Exception e) {
            throw new RuntimeException("Error while updating images: " + e.getMessage());
        }

        return PostMapper.toResponse(post);
    }

    @Override
    public void deletePost(UUID id, UUID userId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));


        if (post.getAdmin() != null) {
            if (!post.getAdmin().getUserId().equals(userId)) {
                throw new RuntimeException("You cannot delete this post");
            }
        } else if (post.getClub() != null) {
            if (!post.getClub().getUserId().equals(userId)) {
                throw new RuntimeException("You cannot delete this post");
            }
        }

        post.setIsDeleted(true);
        postRepository.save(post);
    }

}
