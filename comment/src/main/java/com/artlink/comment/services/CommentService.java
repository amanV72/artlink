package com.artlink.comment.services;

import com.artlink.comment.dto.CommentResponse;
import com.artlink.comment.dto.CreateCommentRequest;
import com.artlink.comment.dto.UpdateCommentRequest;
import com.artlink.comment.dto.events.PostCommentEvent;
import com.artlink.comment.models.Comment;
import com.artlink.comment.repositories.CommentRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepo commentRepo;
    private final StreamBridge streamBridge;

    private CommentResponse mapToResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .postId(comment.getPostId())
                .userId(comment.getUserId())
                .content(comment.getContent())
                .parentId(comment.getParentId())
                .replyCount(comment.getReplyCount())
                .edited(comment.isEdited())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }

    public CommentResponse addComment(String userId, String postId, CreateCommentRequest request) {
        // If this is a reply, verify the parent comment exists and belongs to the same post
        if (request.getParentId() != null) {
            Comment parent = commentRepo.findById(request.getParentId())
                    .orElseThrow(() -> new NoSuchElementException("Parent comment not found"));

            if (!parent.getPostId().equals(postId)) {
                throw new IllegalArgumentException("Parent comment does not belong to this post");
            }

            // Increment the parent's reply count
            parent.setReplyCount(parent.getReplyCount() + 1);
            commentRepo.save(parent);
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(request.getContent());
        comment.setParentId(request.getParentId());
        comment.setReplyCount(0);
        comment.setEdited(false);

        Comment saved = commentRepo.save(comment);
        log.info("User {} commented on post {} (comment: {})", userId, postId, saved.getId());

        // Send Kafka event to update commentCount on the post
        streamBridge.send("postCommentEvent-out-0", new PostCommentEvent(postId, 1));

        return mapToResponse(saved);
    }

    public CommentResponse updateComment(String userId, String commentId, UpdateCommentRequest request) {
        Comment comment = commentRepo.findById(commentId)
                .orElseThrow(() -> new NoSuchElementException("Comment not found"));

        if (!comment.getUserId().equals(userId)) {
            throw new SecurityException("You can only edit your own comments");
        }

        comment.setContent(request.getContent());
        comment.setEdited(true);
        Comment updated = commentRepo.save(comment);

        log.info("User {} edited comment {}", userId, commentId);
        return mapToResponse(updated);
    }

    public void deleteComment(String userId, String commentId) {
        Comment comment = commentRepo.findById(commentId)
                .orElseThrow(() -> new NoSuchElementException("Comment not found"));

        if (!comment.getUserId().equals(userId)) {
            throw new SecurityException("You can only delete your own comments");
        }

        int totalDeleted = 1;

        // If this is a parent comment, cascade delete all replies
        if (comment.getParentId() == null) {
            List<Comment> replies = commentRepo.findByParentId(commentId);
            totalDeleted += replies.size();
            commentRepo.deleteByParentId(commentId);
        } else {
            // This is a reply — decrement the parent's reply count
            commentRepo.findById(comment.getParentId()).ifPresent(parent -> {
                parent.setReplyCount(Math.max(0, parent.getReplyCount() - 1));
                commentRepo.save(parent);
            });
        }

        commentRepo.deleteById(commentId);
        log.info("User {} deleted comment {} (total removed: {})", userId, commentId, totalDeleted);

        // Send Kafka event with negative delta
        streamBridge.send("postCommentEvent-out-0",
                new PostCommentEvent(comment.getPostId(), -totalDeleted));
    }

    public Page<CommentResponse> getTopLevelComments(String postId, int page, int size) {
        return commentRepo
                .findByPostIdAndParentIdIsNullOrderByCreatedAtDesc(postId, PageRequest.of(page, size))
                .map(this::mapToResponse);
    }

    public Page<CommentResponse> getReplies(String parentId, int page, int size) {
        return commentRepo
                .findByParentIdOrderByCreatedAtAsc(parentId, PageRequest.of(page, size))
                .map(this::mapToResponse);
    }

    public CommentResponse getCommentById(String commentId) {
        Comment comment = commentRepo.findById(commentId)
                .orElseThrow(() -> new NoSuchElementException("Comment not found"));
        return mapToResponse(comment);
    }

    public long getCommentCount(String postId) {
        return commentRepo.countByPostId(postId);
    }

}
