package com.artlink.like.controllers;

import com.artlink.like.dto.LikeResponse;
import com.artlink.like.dto.LikeStatusResponse;
import com.artlink.like.dto.LikedUserResponse;
import com.artlink.like.services.LikeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping("/{postId}")
    public ResponseEntity<LikeResponse> likePost(
            @RequestHeader("X-User-ID") String userId,
            @PathVariable String postId) {

        LikeResponse response = likeService.likePost(userId, postId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<LikeResponse> unlikePost(
            @RequestHeader("X-User-ID") String userId,
            @PathVariable String postId) {

        LikeResponse response = likeService.unlikePost(userId, postId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{postId}/status")
    public ResponseEntity<LikeStatusResponse> getLikeStatus(
            @RequestHeader("X-User-ID") String userId,
            @PathVariable String postId) {

        LikeStatusResponse response = likeService.getLikeStatus(userId, postId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{postId}/count")
    public ResponseEntity<Long> getLikeCount(@PathVariable String postId) {
        return ResponseEntity.ok(likeService.getLikeCount(postId));
    }

    @GetMapping("/{postId}/users")
    public ResponseEntity<Page<LikedUserResponse>> getLikedUsers(
            @PathVariable String postId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(likeService.getLikedUsers(postId, page, size));
    }

    @GetMapping("/user")
    public ResponseEntity<Page<String>> getPostsLikedByUser(
            @RequestHeader("X-User-ID") String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(likeService.getPostsLikedByUser(userId, page, size));
    }

}
