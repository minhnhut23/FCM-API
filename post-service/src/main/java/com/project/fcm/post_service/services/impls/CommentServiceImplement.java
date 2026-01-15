package com.project.fcm.post_service.services.impls;

import com.project.fcm.post_service.dtos.requests.CreateCommentRequest;
import com.project.fcm.post_service.dtos.requests.ReplyCommentRequest;
import com.project.fcm.post_service.dtos.requests.UpdateCommentRequest;
import com.project.fcm.post_service.dtos.responses.CommentResponse;
import com.project.fcm.post_service.messaging.NotificationSender;
import com.project.fcm.post_service.models.Comment;
import com.project.fcm.post_service.models.Post;
import com.project.fcm.post_service.models.PostComment;
import com.project.fcm.post_service.repositories.CommentRepository;
import com.project.fcm.post_service.repositories.PostCommentRepository;
import com.project.fcm.post_service.repositories.PostRepository;
import com.project.fcm.post_service.services.CommentService;
import com.project.fcm.post_service.utils.mappers.CommentMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentServiceImplement implements CommentService {

    private final CommentRepository commentRepository;
    private final PostCommentRepository postCommentRepository;
    private final PostRepository postRepository;
    private final NotificationSender notificationSender;


    @Override
    @Transactional
    public CommentResponse createComment(CreateCommentRequest request, UUID postId, UUID userId) {

        if(request.getContent() == null) {
            throw new RuntimeException("Content can not be null!");
        }

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setUserId(userId);

        comment = commentRepository.save(comment);

        PostComment pc = new PostComment();
        pc.setComment(comment);
        pc.setPost(post);

        postCommentRepository.save(pc);
        comment.setPostComment(pc);

        if (post.getClub() != null) {
            if (post.getClub().getUserId() != userId) {
                notificationSender.sendNotification(
                        post.getClub().getUserId(),
                        "Your post get new comment",
                        "/post/" + post.getId()
                );
            }
        } else if (post.getAdmin() != null) {
            if (post.getAdmin().getUserId() != userId) {
                notificationSender.sendNotification(
                        post.getAdmin().getUserId(),
                        "Your post get new comment",
                        "/post/" + post.getId()
                );
            }
        }

        return CommentMapper.toResponse(comment);
    }

    @Override
    public Page<CommentResponse> getCommentByPostId(UUID postId, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Comment> roots = commentRepository
                .findByPostComment_PostIdAndParentCommentIsNullAndIsDeletedFalseOrderByCreatedAtDesc(
                        postId, pageable
                );

        List<CommentResponse> responses = roots.getContent()
                .stream()
                .map(CommentMapper::toPostResponse)
                .toList();

        return new PageImpl<>(responses, pageable, roots.getTotalElements());
    }

    @Override
    @Transactional
    public CommentResponse updateComment(UpdateCommentRequest request, UUID commentId, UUID userId) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found!"));

        if (!comment.getUserId().equals(userId)) throw new RuntimeException("You cannot edit this comment");

        if (request.getContent() == null) throw new RuntimeException("Content can not be null!");

        comment.setContent(request.getContent());

        comment = commentRepository.save(comment);

        return CommentMapper.toResponse(comment);
    }

    @Override
    @Transactional
    public CommentResponse replyComment(ReplyCommentRequest request, UUID commentId, UUID userId) {

        Comment parentComment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found!"));

        if (request.getContent() == null) throw new RuntimeException("Content can not be null!");

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setPostComment(parentComment.getPostComment());
        comment.setParentComment(parentComment);
        comment.setUserId(userId);

        comment = commentRepository.save(comment);

        Post post = comment.getPostComment().getPost();

        if (post.getClub() != null) {
            if (post.getClub().getUserId() != userId) {
                notificationSender.sendNotification(
                        post.getClub().getUserId(),
                        "You get new replied to your comment",
                        "/post/" + post.getId()
                );
            }
        } else if (post.getAdmin() != null) {
            if (post.getAdmin().getUserId() != userId) {
                notificationSender.sendNotification(
                        post.getAdmin().getUserId(),
                        "Your post get new comment",
                        "/post/" + post.getId()
                );
            }
        }

        if (!comment.getUserId().equals(userId)) {
            notificationSender.sendNotification(
                    comment.getUserId(),
                    "Your comment get new reply",
                    "/post/" + post.getId()
            );
        }

        return CommentMapper.toResponse(comment);
    }

    @Override
    public void deleteComment(UUID id, UUID userId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found!"));

        if (!comment.getUserId().equals(userId)) throw new RuntimeException("You cannot edit this comment");

        comment.setIsDeleted(true);
        commentRepository.save(comment);
    }

}
