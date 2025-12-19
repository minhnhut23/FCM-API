package com.project.fcm.post_service.configs;

import com.project.fcm.post_service.clients.ClubClientNoAuth;
import com.project.fcm.post_service.clients.UserClientNoAuth;
import com.project.fcm.post_service.dtos.requests.CreateCommentDataRequest;
import com.project.fcm.post_service.dtos.requests.CreatePostDataRequest;
import com.project.fcm.post_service.dtos.requests.CreatePostInteractionDataRequest;
import com.project.fcm.post_service.dtos.responses.ClubResponse;
import com.project.fcm.post_service.dtos.responses.MemberResponse;
import com.project.fcm.post_service.dtos.responses.UserResponse;
import com.project.fcm.post_service.models.*;
import com.project.fcm.post_service.repositories.*;
import com.project.fcm.post_service.seed.EmojiData;
import com.project.fcm.post_service.seed.PostData;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.project.fcm.post_service.utils.PostUtil.extractHashtags;


@AllArgsConstructor
@Configuration
public class DataInitializer {

    private final UserClientNoAuth userClient;
    private final ClubClientNoAuth clientNoAuth;

    @Bean
    @Transactional
    CommandLineRunner initData(EmojiRepository emojiRepository,
                               PostRepository postRepository,
                               PostAdminRepository adminRepository,
                               PostClubRepository clubRepository,
                               CommentRepository commentRepository,
                               PostCommentRepository postCommentRepository,
                               PostInteractionRepository interactionRepository,
                               HashtagRepository hashtagRepository,
                               PostHashtagRepository postHashtagRepository,
                               PostImageRepository imageRepository) {
        return args -> {

            EmojiData.sampleEmoji().forEach(req -> {
                if (emojiRepository.existsByCodeOrIconIgnoreCase(req.getCode(), req.getIcon())) {
                    System.out.println("Emoji: " + req.getCode() + " already exists, skipping.");
                } else {
                    Emoji emoji = new Emoji();
                    emoji.setCode(req.getCode());
                    emoji.setIcon(req.getIcon());

                    emojiRepository.save(emoji);

                    System.out.println("Create emoji: " + emoji.getCode() + " successfully!");
                }
            });

            System.out.println("✔ Sample emojis initialized.");


                List<CreatePostDataRequest> sampleData = PostData.samplePost();
                System.out.println("Total posts to process: " + sampleData.size());
                sampleData.forEach(req -> {
                    UserResponse userPost = userClient.getUserByEmail(req.getEmail());
                    String cleanContent = req.getContent().trim();

                    if (postRepository.existsByContentIgnoreCase(cleanContent)) {
                        System.out.println("Post already existed, skipping: " + req.getEmail());
                        return;
                    }

                    if (userPost == null) return;
                    ClubResponse club = clientNoAuth.getClubByName(req.getClubName());
                    MemberResponse member = clientNoAuth.getMemberByUserAndClub(club.getId(), userPost.getId());

                    Post post = new Post();
                    post.setContent(cleanContent);
                    postRepository.save(post);

                    handleStudentPost(club, member, post, userPost, clubRepository);

                    List<String> tags = extractHashtags(req.getContent());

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

                        for (Hashtag tag : allTags) {
                            PostHashtag ph = new PostHashtag();
                            ph.setPost(post);
                            ph.setHashtag(tag);
                            postHashtagRepository.save(ph);
                        }
                    }

                    if (req.getComments() != null) {
                        req.getComments().forEach(cm -> handleComment(cm, post, commentRepository, postCommentRepository));
                    }

                    if (req.getInteractions() != null) {
                        req.getInteractions().forEach(rc -> handleReaction(rc, post, emojiRepository, interactionRepository));
                    }

                    System.out.println("DEBUG: Post by " + req.getEmail() + " | Images in Request: " + req.getImages());

                    if (req.getImages() != null) {
                        System.out.println("===============image number: " + req.getImages().size());
                        req.getImages().forEach(
                                img -> {
                                    PostImage postImage = new PostImage();
                                    postImage.setUrl(img);
                                    postImage.setPost(post);

                                    imageRepository.save(postImage);
                                });
                    }
                });
                System.out.println("✔ Sample post initialized.");


        };
    }

    private void handleStudentPost(ClubResponse club, MemberResponse member, Post post,
                                   UserResponse userPost, PostClubRepository clubRepository) {


        if (member == null) {
            System.out.println("Member not found in club: " + club);
            return;
        }


        boolean isLeader = "ACTIVE".equalsIgnoreCase(member.getStatus()) &&
                ("PRESIDENT".equalsIgnoreCase(member.getClubRole()) ||
                        "VICE_PRESIDENT".equalsIgnoreCase(member.getClubRole()));

        if (!isLeader) {
            System.out.println("Invalid role");
            return;
        }

        PostClub postClub = new PostClub();
        postClub.setUserId(member.getUserId());
        postClub.setClubId(club.getId());
        postClub.setPost(post);

        clubRepository.save(postClub);
        post.setClub(postClub);
    }

//    private void handleAdminPost(Post post, UserResponse userPost,
//                                 PostAdminRepository adminRepository) {
//        PostAdmin postAdmin = new PostAdmin();
//        postAdmin.setUserId(userPost.getId());
//        postAdmin.setPost(post);
//
//        adminRepository.save(postAdmin);
//        post.setAdmin(postAdmin);
//    }

    private void handleComment(CreateCommentDataRequest cm, Post post,
                               CommentRepository commentRepository, PostCommentRepository postCommentRepository) {
        UserResponse userCm = userClient.getUserByEmail(cm.getEmail());

        if (commentRepository.existsByUserIdAndContentIgnoreCase(userCm.getId(), cm.getContent())) {
            System.out.println("Comment already exists, skipping.");
            return;
        }

        Comment comment = new Comment();
        comment.setContent(cm.getContent());
        comment.setUserId(userCm.getId());

        commentRepository.save(comment);

        PostComment postComment = new PostComment();
        postComment.setComment(comment);
        postComment.setPost(post);
        postCommentRepository.save(postComment);

        comment.setPostComment(postComment);

        if (cm.getReplies() != null && !cm.getReplies().isEmpty()) {
            cm.getReplies().forEach(replyReq ->
                    handleReplyComment(replyReq, comment, commentRepository, postCommentRepository)
            );
        }
    }

    private void handleReplyComment(CreateCommentDataRequest replyReq, Comment parent,
                                    CommentRepository commentRepository, PostCommentRepository postCommentRepository) {
        UserResponse userReply = userClient.getUserByEmail(replyReq.getEmail());

        if (commentRepository.existsByUserIdAndContentIgnoreCase(userReply.getId(), replyReq.getContent())) {
            System.out.println("Reply already exists, skipping.");
            return;
        }

        Comment reply = new Comment();
        reply.setContent(replyReq.getContent());
        reply.setUserId(userReply.getId());
        reply.setParentComment(parent);

        commentRepository.save(reply);

        PostComment postComment = new PostComment();
        postComment.setComment(reply);
        postComment.setPost(parent.getPostComment().getPost());
        postCommentRepository.save(postComment);

        reply.setPostComment(postComment);

        if (replyReq.getReplies() != null && !replyReq.getReplies().isEmpty()) {
            replyReq.getReplies().forEach(child -> handleReplyComment(child, reply, commentRepository, postCommentRepository));
        }
    }

    private void handleReaction(CreatePostInteractionDataRequest rc, Post post,
                                EmojiRepository emojiRepository, PostInteractionRepository interactionRepository) {
        UserResponse userRc = userClient.getUserByEmail(rc.getEmail());
        Emoji emoji = emojiRepository.findByCode(rc.getCode())
                .orElseThrow(() -> new RuntimeException("Emoji not found: " + rc.getCode()));

        PostInteraction interaction = new PostInteraction();
        interaction.setPost(post);
        interaction.setEmoji(emoji);
        interaction.setUserId(userRc.getId());

        interactionRepository.save(interaction);
    }
}
