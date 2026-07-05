package com.artlink.post.kafka;

import com.artlink.post.kafka.dto.PostCommentEvent;
import com.artlink.post.kafka.dto.PostLikeEvent;
import com.artlink.post.models.Post;
import com.artlink.post.services.PostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Slf4j
@Component
@RequiredArgsConstructor
public class PostCounterConsumer {

    private final PostService postService;

    @Bean
    public Consumer<PostLikeEvent> postLikeEvent() {
        return event -> {
            log.info("Received like event: postId={}, action={}", event.getPostId(), event.getAction());
            Post updated;
            if ("LIKED".equals(event.getAction())) {
                updated = postService.incrementLikeCount(event.getPostId());
            } else if ("UNLIKED".equals(event.getAction())) {
                updated = postService.decrementLikeCount(event.getPostId());
            } else {
                log.warn("Unknown like action: {}", event.getAction());
                return;
            }
            // Sync updated post to Elasticsearch via Search Service
            postService.publishPostEvent(updated);
        };
    }

    @Bean
    public Consumer<PostCommentEvent> postCommentEvent() {
        return event -> {
            log.info("Received comment event: postId={}, delta={}", event.getPostId(), event.getDelta());
            Post updated = postService.updateCommentCount(event.getPostId(), event.getDelta());
            // Sync updated post to Elasticsearch via Search Service
            postService.publishPostEvent(updated);
        };
    }

}
