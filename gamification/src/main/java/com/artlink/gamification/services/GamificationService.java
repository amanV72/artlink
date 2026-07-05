package com.artlink.gamification.services;

import com.artlink.gamification.dto.ArtScoreResponse;
import com.artlink.gamification.dto.LeaderboardEntry;
import com.artlink.gamification.dto.PostTierResponse;
import com.artlink.gamification.kafka.dto.PostResponseEvent;
import com.artlink.gamification.models.EngagementTier;
import com.artlink.gamification.models.PostEngagement;
import com.artlink.gamification.models.UserArtScore;
import com.artlink.gamification.repositories.PostEngagementRepo;
import com.artlink.gamification.repositories.UserArtScoreRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class GamificationService {

    private static final int STAR_XP = 15;

    private static final long[] LEVEL_THRESHOLDS = {
            0, 200, 1_000, 3_000, 8_000, 20_000, 50_000, 100_000
    };

    private final PostEngagementRepo postEngagementRepo;
    private final UserArtScoreRepo userArtScoreRepo;

    // ==================== POST ENGAGEMENT ====================

    /**
     * Process a post event from Kafka.
     * Evaluates the post's engagement, determines if the tier has changed,
     * and updates the author's ArtScore if so.
     */
    @Transactional
    public void processPostEvent(PostResponseEvent event) {
        long totalEngagement = event.getLikeCount() + event.getCommentCount();
        EngagementTier newTier = EngagementTier.fromEngagement(totalEngagement);

        PostEngagement pe = postEngagementRepo.findByPostId(event.getId())
                .orElse(null);

        if (pe == null) {
            // First time seeing this post — register it
            pe = new PostEngagement();
            pe.setPostId(event.getId());
            pe.setAuthorUserId(event.getUserId());
            pe.setCurrentTier(newTier);
            pe.setXpAwarded(newTier.getXp());
            pe.setLastUpdated(Instant.now());
            postEngagementRepo.save(pe);

            // Award initial tier XP (could be 0 for UNNOTICED)
            if (newTier.getXp() > 0) {
                addPostXp(event.getUserId(), newTier.getXp());
                log.info("Post {} by user {} entered tier {} → +{} XP",
                        event.getId(), event.getUserId(), newTier.name(), newTier.getXp());
            }
            return;
        }

        // Post already tracked — check if tier changed
        EngagementTier oldTier = pe.getCurrentTier();

        pe.setCurrentTier(newTier);
        pe.setLastUpdated(Instant.now());

        if (newTier != oldTier) {
            // Tier changed — calculate XP delta
            int xpDelta = newTier.getXp() - oldTier.getXp();
            pe.setXpAwarded(newTier.getXp());
            postEngagementRepo.save(pe);

            addPostXp(pe.getAuthorUserId(), xpDelta);
            log.info("Post {} tier changed: {} → {} (XP delta: {})",
                    event.getId(), oldTier.name(), newTier.name(), xpDelta);
        } else {
            // Same tier — just save updated counts, no XP change
            postEngagementRepo.save(pe);
        }
    }

    // ==================== STAR XP ====================

    /**
     * Handle a star event: +15 XP for STARRED, -15 XP for UNSTARRED.
     */
    @Transactional
    public void processStarEvent(String receiverId, String action) {
        UserArtScore score = getOrCreateArtScore(receiverId);

        if ("STARRED".equals(action)) {
            score.setStarXp(score.getStarXp() + STAR_XP);
            log.info("User {} received a star → +{} star XP", receiverId, STAR_XP);
        } else if ("UNSTARRED".equals(action)) {
            score.setStarXp(Math.max(0, score.getStarXp() - STAR_XP));
            log.info("User {} lost a star → -{} star XP", receiverId, STAR_XP);
        }

        score.recalculate();
        userArtScoreRepo.save(score);
    }

    // ==================== QUERIES ====================

    public ArtScoreResponse getArtScore(String userId) {
        UserArtScore score = getOrCreateArtScore(userId);
        return mapToResponse(score);
    }

    public List<PostTierResponse> getUserPostTiers(String userId) {
        return postEngagementRepo.findByAuthorUserIdOrderByXpAwardedDesc(userId)
                .stream()
                .map(pe -> PostTierResponse.builder()
                        .postId(pe.getPostId())
                        .currentTier(pe.getCurrentTier().name())
                        .xpAwarded(pe.getXpAwarded())
                        .build())
                .toList();
    }

    public List<LeaderboardEntry> getLeaderboard() {
        AtomicInteger rank = new AtomicInteger(1);
        return userArtScoreRepo.findTop10ByOrderByTotalXpDesc()
                .stream()
                .map(score -> LeaderboardEntry.builder()
                        .rank(rank.getAndIncrement())
                        .userId(score.getUserId())
                        .totalXp(score.getTotalXp())
                        .level(score.getLevel())
                        .title(score.getTitle())
                        .build())
                .toList();
    }

    // ==================== HELPERS ====================

    private void addPostXp(String userId, int xpDelta) {
        UserArtScore score = getOrCreateArtScore(userId);
        score.setPostXp(Math.max(0, score.getPostXp() + xpDelta));
        score.recalculate();
        userArtScoreRepo.save(score);
    }

    private UserArtScore getOrCreateArtScore(String userId) {
        return userArtScoreRepo.findByUserId(userId)
                .orElseGet(() -> {
                    UserArtScore newScore = new UserArtScore();
                    newScore.setUserId(userId);
                    newScore.setPostXp(0);
                    newScore.setStarXp(0);
                    newScore.setTotalXp(0);
                    newScore.setLevel(1);
                    newScore.setTitle("Spark");
                    newScore.setUpdatedAt(Instant.now());
                    return userArtScoreRepo.save(newScore);
                });
    }

    private ArtScoreResponse mapToResponse(UserArtScore score) {
        long xpToNext = calculateXpToNextLevel(score.getTotalXp(), score.getLevel());
        return ArtScoreResponse.builder()
                .userId(score.getUserId())
                .postXp(score.getPostXp())
                .starXp(score.getStarXp())
                .totalXp(score.getTotalXp())
                .level(score.getLevel())
                .title(score.getTitle())
                .xpToNextLevel(xpToNext)
                .build();
    }

    private long calculateXpToNextLevel(long totalXp, int currentLevel) {
        if (currentLevel >= 8) return 0; // Max level
        return LEVEL_THRESHOLDS[currentLevel] - totalXp;
    }
}
