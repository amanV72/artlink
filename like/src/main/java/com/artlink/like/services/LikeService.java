package com.artlink.like.services;

import com.artlink.like.dto.LikeResponse;
import com.artlink.like.dto.LikeStatusResponse;
import com.artlink.like.dto.LikedUserResponse;
import com.artlink.like.dto.events.PostLikeEvent;
import com.artlink.like.models.PostLike;
import com.artlink.like.repositories.PostLikeRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LikeService {

    private final PostLikeRepo postLikeRepo;
    private final StreamBridge streamBridge;

    @Transactional
    public LikeResponse likePost(String userId, String postId) {
        if (postLikeRepo.existsByUserIdAndPostId(userId, postId)) {
            long count = postLikeRepo.countByPostId(postId);
            return LikeResponse.builder()
                    .postId(postId)
                    .liked(true)
                    .likeCount(count)
                    .build();
        }

        PostLike postLike = new PostLike();
        postLike.setUserId(userId);
        postLike.setPostId(postId);
        postLikeRepo.save(postLike);

        long count = postLikeRepo.countByPostId(postId);

        streamBridge.send("postLikeEvent-out-0", new PostLikeEvent(postId, "LIKED"));
        log.info("User {} liked post {}. Total likes: {}", userId, postId, count);

        return LikeResponse.builder()
                .postId(postId)
                .liked(true)
                .likeCount(count)
                .build();
    }

    @Transactional
    public LikeResponse unlikePost(String userId, String postId) {
        int deleted = postLikeRepo.deleteByUserIdAndPostId(userId, postId);

        long count = postLikeRepo.countByPostId(postId);

        if (deleted > 0) {
            streamBridge.send("postLikeEvent-out-0", new PostLikeEvent(postId, "UNLIKED"));
            log.info("User {} unliked post {}. Total likes: {}", userId, postId, count);
        }

        return LikeResponse.builder()
                .postId(postId)
                .liked(false)
                .likeCount(count)
                .build();
    }

    public LikeStatusResponse getLikeStatus(String userId, String postId) {
        boolean liked = postLikeRepo.existsByUserIdAndPostId(userId, postId);
        return LikeStatusResponse.builder()
                .postId(postId)
                .liked(liked)
                .build();
    }

    public long getLikeCount(String postId) {
        return postLikeRepo.countByPostId(postId);
    }

    public Page<LikedUserResponse> getLikedUsers(String postId, int page, int size) {
        Page<PostLike> likes = postLikeRepo.findByPostIdOrderByCreatedAtDesc(
                postId, PageRequest.of(page, size)
        );
        return likes.map(like -> LikedUserResponse.builder()
                .userId(like.getUserId())
                .likedAt(like.getCreatedAt())
                .build()
        );
    }

    public Page<String> getPostsLikedByUser(String userId, int page, int size) {
        Page<PostLike> likes = postLikeRepo.findByUserIdOrderByCreatedAtDesc(
                userId, PageRequest.of(page, size)
        );
        return likes.map(PostLike::getPostId);
    }

}
