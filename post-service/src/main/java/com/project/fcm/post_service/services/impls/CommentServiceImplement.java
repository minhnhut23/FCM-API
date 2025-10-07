package com.project.fcm.post_service.services.impls;

import com.project.fcm.post_service.dtos.requests.CreateCommentRequest;
import com.project.fcm.post_service.dtos.requests.UpdateCommentRequest;
import com.project.fcm.post_service.dtos.responses.CommentResponse;
import com.project.fcm.post_service.models.Comment;
import com.project.fcm.post_service.models.Post;
import com.project.fcm.post_service.models.PostComment;
import com.project.fcm.post_service.repositories.CommentRepository;
import com.project.fcm.post_service.repositories.PostCommentRepository;
import com.project.fcm.post_service.repositories.PostRepository;
import com.project.fcm.post_service.services.CommentService;
import com.project.fcm.post_service.utils.mappers.CommentMapper;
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
public class CommentServiceImplement implements CommentService {

    private final CommentRepository commentRepository;
    private final PostCommentRepository postCommentRepository;
    private final PostRepository postRepository;

    @Override
    public CommentResponse createComment(CreateCommentRequest request, UUID userId) {

        if(request.getContent() == null) {
            throw new RuntimeException("Content can not be null!");
        }

        Post post = postRepository.findById(request.getPostId())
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

        return CommentMapper.toResponse(comment);
    }

    @Override
    public Page<CommentResponse> findCommentByPostId(UUID postId, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Comment> comments = commentRepository.findByPost_PostIdOrderByCreatedAtDesc(postId, pageable);

        List<CommentResponse> commentResponseList = comments.getContent()
                .stream()
                .filter(Objects::nonNull)
                .map(CommentMapper::toResponse)
                .toList();

        return new PageImpl<>(commentResponseList, pageable, comments.getTotalElements());
    }

    @Override
    public CommentResponse updateComment(UpdateCommentRequest request, UUID userId) {

        Comment comment = commentRepository.findById(request.getCommentId())
                .orElseThrow(() -> new RuntimeException("Comment not found!"));

        if (comment.getUserId() != userId) throw new RuntimeException("You cannot edit this post");

        if (request.getContent() == null) throw new RuntimeException("Content can not be null!");

        comment.setContent(request.getContent());

        comment = commentRepository.save(comment);

        return CommentMapper.toResponse(comment);
    }

}
