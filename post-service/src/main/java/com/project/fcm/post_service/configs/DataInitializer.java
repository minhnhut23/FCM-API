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
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@AllArgsConstructor
@Configuration
public class DataInitializer {

    private final UserClientNoAuth userClient;
    private final ClubClientNoAuth clientNoAuth;

    @Bean
    CommandLineRunner initData(EmojiRepository emojiRepository,
                               PostRepository postRepository,
                               PostAdminRepository adminRepository,
                               PostClubRepository clubRepository,
                               CommentRepository commentRepository,
                               PostCommentRepository postCommentRepository,
                               PostInteractionRepository interactionRepository) {
        return args -> {

            EmojiData.sampleEmoji().forEach(req -> {
                if(emojiRepository.existsByCodeOrIconIgnoreCase(req.getCode(), req.getIcon())) {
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

//            PostData.samplePost().forEach(req -> {
//                UserResponse userPost = userClient.getUserByEmail(req.getEmail());
//
//                boolean postExists = switch (userPost.getRole().toUpperCase()) {
//                    case "ADMIN" ->
//                            postRepository.existsByContentIgnoreCaseAndAdmin_UserId(req.getContent(), userPost.getId());
//                    case "STUDENT" -> {
//                        if (req.getClubName() != null) {
//                            ClubResponse club = clientNoAuth.getClubByName(req.getClubName());
//                            MemberResponse member = clientNoAuth.getMemberByUserAndClub(club.getId(), userPost.getId());
//                            yield member != null &&
//                                    postRepository.existsByContentIgnoreCaseAndClub_UserId(req.getContent(), member.getUserId());
//                        }
//                        yield false;
//                    }
//                    default -> false;
//                };
//
//                if (postExists) {
//                    System.out.println("Post already exists for this user, skipping.");
//                    return;
//                }
//
//                Post post = new Post();
//                post.setContent(req.getContent());
//                postRepository.save(post);
//
//                switch (userPost.getRole().toUpperCase()) {
//                    case "STUDENT" -> handleStudentPost(req, post, userPost, clubRepository);
//                    case "ADMIN" -> handleAdminPost(post, userPost, adminRepository);
//                }
//
//                if (req.getComments() != null) {
//                    req.getComments().forEach(cm -> handleComment(cm, post, commentRepository, postCommentRepository));
//                }
//
//                if (req.getInteractions() != null) {
//                    req.getInteractions().forEach(rc -> handleReaction(rc, post, emojiRepository, interactionRepository));
//                }
//            });
            System.out.println("✔ Sample post initialized.");

        };
    }

    private void handleStudentPost(CreatePostDataRequest req, Post post,
                                   UserResponse userPost, PostClubRepository clubRepository) {
        if (req.getClubName() == null) return;

        ClubResponse club = clientNoAuth.getClubByName(req.getClubName());
        MemberResponse member = clientNoAuth.getMemberByUserAndClub(club.getId(), userPost.getId());

        if (member == null) return;

        boolean isLeader = "ACTIVE".equalsIgnoreCase(member.getStatus()) &&
                ("PRESIDENT".equalsIgnoreCase(member.getRoleName()) ||
                        "VICE_PRESIDENT".equalsIgnoreCase(member.getRoleName()));

        if (!isLeader) return;

        PostClub postClub = new PostClub();
        postClub.setUserId(member.getUserId());
        postClub.setClubId(member.getClubId());
        postClub.setPost(post);

        clubRepository.save(postClub);
        post.setClub(postClub);
    }

    private void handleAdminPost(Post post, UserResponse userPost,
                                 PostAdminRepository adminRepository) {
        PostAdmin postAdmin = new PostAdmin();
        postAdmin.setUserId(userPost.getId());
        postAdmin.setPost(post);

        adminRepository.save(postAdmin);
        post.setAdmin(postAdmin);
    }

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
        postComment.setPost(reply.getPostComment().getPost());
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
