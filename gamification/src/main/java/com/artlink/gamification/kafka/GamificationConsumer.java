package com.artlink.gamification.kafka;

import com.artlink.gamification.kafka.dto.PostResponseEvent;
import com.artlink.gamification.kafka.dto.StarEvent;
import com.artlink.gamification.services.GamificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Slf4j
@Component
@RequiredArgsConstructor
public class GamificationConsumer {

    private final GamificationService gamificationService;

    /**
     * Consumes post-events topic.
     * Fired on post creation AND after like/comment counter updates.
     * Evaluates per-post engagement tier and awards XP on tier changes.
     */
    @Bean
    public Consumer<PostResponseEvent> gamificationPostEvent() {
        return event -> {
            log.info("Gamification received post event: postId={}, likes={}, comments={}",
                    event.getId(), event.getLikeCount(), event.getCommentCount());
            gamificationService.processPostEvent(event);
        };
    }

    /**
     * Consumes star-events topic.
     * Awards/removes 15 XP per star on the receiver's ArtScore.
     */
    @Bean
    public Consumer<StarEvent> starEvent() {
        return event -> {
            log.info("Gamification received star event: receiver={}, action={}",
                    event.getReceiverId(), event.getAction());
            gamificationService.processStarEvent(event.getReceiverId(), event.getAction());
        };
    }

}
