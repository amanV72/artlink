package com.artlink.post.services;

import com.artlink.post.dtos.MediaDto;
import com.artlink.post.dtos.PostRequestDto;
import com.artlink.post.dtos.PostResponseDto;
import com.artlink.post.kafka.dto.PostResponseEvent;
import com.artlink.post.models.Media;
import com.artlink.post.models.Post;
import com.artlink.post.repo.PostRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepo postRepo;
    private final MongoTemplate mongoTemplate;
    private final StreamBridge streamBridge;


    public Post mapToPost(PostRequestDto requestDto, String userId) {
        Post post = new Post();
        post.setUserId(userId);
        post.setCaption(requestDto.getCaption());
        post.setTags(requestDto.getTags());
        post.setMedia(requestDto.getMediaDto().stream().map(dto -> {
                    Media media = new Media();
                    media.setId(dto.getId());
                    media.setUrl(dto.getUrl());
                    media.setType(dto.getType());
                    return media;
                }).toList()
        );
        post.setLikeCount(0);
        post.setCommentCount(0);
        return post;
    }

    public PostResponseDto mapToPostResponse(Post post) {
        PostResponseDto postResponseDto = new PostResponseDto();
        postResponseDto.setId(post.getId());
        postResponseDto.setUserId(post.getUserId());
        postResponseDto.setCaption(post.getCaption());
        postResponseDto.setTags(post.getTags());
        postResponseDto.setMedia(post.getMedia().stream().map(media -> {
                    MediaDto dto = new MediaDto();
                    dto.setId(media.getId());
                    dto.setUrl(media.getUrl());
                    dto.setType(media.getType());
                    return dto;
                }).toList()
        );
        postResponseDto.setLikeCount(post.getLikeCount());
        postResponseDto.setCommentCount(post.getCommentCount());
        postResponseDto.setCreatedAt(post.getCreatedAt());
        return postResponseDto;
    }


    public void createPost(PostRequestDto requestDto, String userId) {
        Post post = mapToPost(requestDto, userId);
        log.info("Creating post for userId: {}", userId);
        Post saved = postRepo.save(post);
        log.info("Post created: {}", saved.getId());

        // Publish to Kafka for Search Service indexing
        publishPostEvent(saved);
    }

    public PostResponseDto getPostById(String postId) {
        Post post = postRepo.findById(postId).orElseThrow();
        return mapToPostResponse(post);
    }

    public List<PostResponseDto> getPostByUserId(String userId) {
        List<Post> posts = postRepo.findByUserIdOrderByCreatedAtDesc(userId).orElseThrow();
        return posts
                .stream()
                .map(this::mapToPostResponse).toList();

    }

    public List<PostResponseDto> getPostsByTag(String tag) {
        List<Post> posts = postRepo.findByTagsOrderByCreatedAtDesc(tag).orElseThrow();
        return posts
                .stream()
                .map(this::mapToPostResponse).toList();
    }

    public List<PostResponseDto> getPostsForFeed() {
        List<Post> posts = postRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 10)).orElseThrow();
        return posts
                .stream()
                .map(this::mapToPostResponse).toList();
    }

    /**
     * Atomically increment likeCount and return the updated Post.
     * Uses findAndModify to avoid a separate read after update.
     */
    public Post incrementLikeCount(String postId) {
        Query query = Query.query(Criteria.where("id").is(postId));
        Update update = new Update().inc("likeCount", 1);
        Post updated = mongoTemplate.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true), Post.class);
        log.info("Incremented likeCount for post {}", postId);
        return updated;
    }

    /**
     * Atomically decrement likeCount and return the updated Post.
     */
    public Post decrementLikeCount(String postId) {
        Query query = Query.query(Criteria.where("id").is(postId));
        Update update = new Update().inc("likeCount", -1);
        Post updated = mongoTemplate.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true), Post.class);
        log.info("Decremented likeCount for post {}", postId);
        return updated;
    }

    /**
     * Atomically update commentCount by delta and return the updated Post.
     */
    public Post updateCommentCount(String postId, int delta) {
        Query query = Query.query(Criteria.where("id").is(postId));
        Update update = new Update().inc("commentCount", delta);
        Post updated = mongoTemplate.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true), Post.class);
        log.info("Updated commentCount for post {} by delta {}", postId, delta);
        return updated;
    }

    /**
     * Publish a post snapshot to Kafka for Search Service indexing.
     * The Search Service uses the post's MongoDB ID as the ES document ID,
     * so save() always upserts — no duplicates.
     */
    public void publishPostEvent(Post post) {
        if (post == null) {
            log.warn("Cannot publish event for null post");
            return;
        }
        PostResponseEvent event = new PostResponseEvent(
                post.getId(),
                post.getUserId(),
                post.getCaption(),
                post.getTags(),
                post.getLikeCount(),
                post.getCommentCount(),
                post.getCreatedAt()
        );
        streamBridge.send("postEvent-out-0", event);
        log.info("Published post event to Kafka: postId={}", post.getId());
    }
}
