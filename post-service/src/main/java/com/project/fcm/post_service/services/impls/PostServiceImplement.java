package com.project.fcm.post_service.services.impls;

import com.project.fcm.post_service.clients.ClubClient;
import com.project.fcm.post_service.dtos.requests.CreatePostRequest;
import com.project.fcm.post_service.dtos.requests.UpdatePostRequest;
import com.project.fcm.post_service.dtos.responses.ClubFollowResponse;
import com.project.fcm.post_service.dtos.responses.MemberResponse;
import com.project.fcm.post_service.dtos.responses.PostResponse;
import com.project.fcm.post_service.messaging.NotificationSender;
import com.project.fcm.post_service.models.*;
import com.project.fcm.post_service.repositories.*;
import com.project.fcm.post_service.services.CloudinaryService;
import com.project.fcm.post_service.services.PostService;
import com.project.fcm.post_service.utils.mappers.PostMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

import static com.project.fcm.post_service.utils.PostUtil.extractHashtags;

@Service
@RequiredArgsConstructor
public class PostServiceImplement implements PostService {

    private final PostRepository postRepository;
    private final PostAdminRepository postAdminRepository;
    private final PostClubRepository postClubRepository;
    private final ClubClient clubClient;
    private final NotificationSender notificationSender;
    private final HashtagRepository hashtagRepository;
    private final PostHashtagRepository postHashtagRepository;
    private final CloudinaryService cloudinaryService;
    private final PostImageRepository postImageRepository;

    @Override
    public PostResponse createPost(CreatePostRequest request, UUID userId, String role) {

        Post post = new Post();

        if (request.getContent() == null || request.getContent().isBlank()) {
            throw new RuntimeException("Content can not be null!");
        }
        post.setContent(request.getContent());
        postRepository.save(post);

        List<String> tags = extractHashtags(request.getContent());

        if (!tags.isEmpty()) {
            List<Hashtag> existingTags = hashtagRepository.findAllByNameInIgnoreCase(tags);

            Set<String> existingNames = existingTags.stream()
                    .map(h -> h.getName().toLowerCase())
                    .collect(Collectors.toSet());

            List<Hashtag> newTags = tags.stream()
                    .map(String::toLowerCase)
                    .filter(name -> !existingNames.contains(name))
                    .map(name -> {
                        Hashtag h = new Hashtag();
                        h.setName(name);
                        return h;
                    })
                    .toList();

            List<Hashtag> savedNewTags = hashtagRepository.saveAll(newTags);

            List<Hashtag> allTags = new ArrayList<>(existingTags);
            allTags.addAll(savedNewTags);

            if (post.getHashtags() == null) {
                post.setHashtags(new ArrayList<>());
            } else {
                post.getHashtags().clear();
            }

            for (Hashtag tag : allTags) {
                PostHashtag ph = new PostHashtag();
                ph.setPost(post);
                ph.setHashtag(tag);
                postHashtagRepository.save(ph);
                post.getHashtags().add(ph);
            }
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

        post.setContent(request.getContent());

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
                postRepository.save(post);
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
            postRepository.save(post);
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
                .filter(post -> !Boolean.TRUE.equals(post.getIsDeleted()))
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
    public PostResponse updatePost(UpdatePostRequest request, UUID postId, UUID userId, List<MultipartFile> images) {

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

        List<String> tags = extractHashtags(request.getContent());

        postHashtagRepository.deleteAllByPost(post);

        if (!tags.isEmpty()) {
            List<Hashtag> existingTags = hashtagRepository.findAllByNameInIgnoreCase(tags);

            Set<String> existingNames = existingTags.stream()
                    .map(h -> h.getName().toLowerCase())
                    .collect(Collectors.toSet());

            List<Hashtag> newTags = tags.stream()
                    .map(String::toLowerCase)
                    .filter(name -> !existingNames.contains(name))
                    .map(name -> {
                        Hashtag h = new Hashtag();
                        h.setName(name);
                        return h;
                    })
                    .toList();

            List<Hashtag> savedNewTags = hashtagRepository.saveAll(newTags);

            List<Hashtag> allTags = new ArrayList<>(existingTags);
            allTags.addAll(savedNewTags);

            if (post.getHashtags() == null) {
                post.setHashtags(new ArrayList<>());
            } else {
                post.getHashtags().clear();
            }

            for (Hashtag tag : allTags) {
                PostHashtag ph = new PostHashtag();
                ph.setPost(post);
                ph.setHashtag(tag);
                postHashtagRepository.save(ph);
                post.getHashtags().add(ph);
            }
        }

        try {
            if (images != null && !images.isEmpty()) {
                // Xóa ảnh cũ
                for (PostImage oldImg : post.getImages()) {
                    String oldPublicId = cloudinaryService.extractPublicIdFromUrl(oldImg.getUrl());
                    if (oldPublicId != null) {
                        cloudinaryService.deleteImage(oldPublicId);
                    }
                }
                postImageRepository.deleteAll(post.getImages());

                // Upload ảnh mới
                List<PostImage> newImages = new ArrayList<>();
                for (MultipartFile file : images) {
                    String imageUrl = cloudinaryService.uploadImage(file);

                    PostImage newImg = new PostImage();
                    newImg.setUrl(imageUrl);
                    newImg.setPost(post);
                    newImages.add(newImg);
                }

                post.setImages(newImages);
                postImageRepository.saveAll(newImages);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error while updating images: " + e.getMessage());
        }

        return PostMapper.toResponse(post);
    }

    @Override
    public Page<PostResponse> getByHashtag(String hashtag, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        List<PostHashtag> postHashtags = postHashtagRepository.findAllByHashtag_NameIgnoreCase(hashtag);

        List<Post> posts = postHashtags.stream()
                .map(PostHashtag::getPost)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(Post::getCreatedAt).reversed())
                .toList();

        List<PostResponse> responses = posts.stream()
                .filter(post -> !Boolean.TRUE.equals(post.getIsDeleted()))
                .map(PostMapper::toResponse)
                .toList();

        return new PageImpl<>(responses, pageable, posts.size());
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
