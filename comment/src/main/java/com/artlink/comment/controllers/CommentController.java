package com.artlink.comment.controllers;

import com.artlink.comment.dto.CommentResponse;
import com.artlink.comment.dto.CreateCommentRequest;
import com.artlink.comment.dto.UpdateCommentRequest;
import com.artlink.comment.services.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/{postId}")
    public ResponseEntity<CommentResponse> addComment(
            @RequestHeader("X-User-ID") String userId,
            @PathVariable String postId,
            @Valid @RequestBody CreateCommentRequest request) {

        CommentResponse response = commentService.addComment(userId, postId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(
            @RequestHeader("X-User-ID") String userId,
            @PathVariable String commentId,
            @Valid @RequestBody UpdateCommentRequest request) {

        CommentResponse response = commentService.updateComment(userId, commentId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @RequestHeader("X-User-ID") String userId,
            @PathVariable String commentId) {

        commentService.deleteComment(userId, commentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<Page<CommentResponse>> getTopLevelComments(
            @PathVariable String postId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(commentService.getTopLevelComments(postId, page, size));
    }

    @GetMapping("/{parentId}/replies")
    public ResponseEntity<Page<CommentResponse>> getReplies(
            @PathVariable String parentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(commentService.getReplies(parentId, page, size));
    }

    @GetMapping("/{commentId}")
    public ResponseEntity<CommentResponse> getComment(@PathVariable String commentId) {
        return ResponseEntity.ok(commentService.getCommentById(commentId));
    }

    @GetMapping("/count/{postId}")
    public ResponseEntity<Long> getCommentCount(@PathVariable String postId) {
        return ResponseEntity.ok(commentService.getCommentCount(postId));
    }

}
