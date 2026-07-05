package com.artlink.gamification.controllers;

import com.artlink.gamification.dto.ArtScoreResponse;
import com.artlink.gamification.dto.LeaderboardEntry;
import com.artlink.gamification.dto.PostTierResponse;
import com.artlink.gamification.services.GamificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/gamification")
@RequiredArgsConstructor
public class GamificationController {

    private final GamificationService gamificationService;

    /**
     * Get the current user's ArtScore, level, title, and XP breakdown.
     */
    @GetMapping("/artscore")
    public ResponseEntity<ArtScoreResponse> getMyArtScore(
            @RequestHeader("X-User-ID") String userId) {
        return ResponseEntity.ok(gamificationService.getArtScore(userId));
    }

    /**
     * Get any user's ArtScore by their ID.
     */
    @GetMapping("/artscore/{userId}")
    public ResponseEntity<ArtScoreResponse> getUserArtScore(
            @PathVariable String userId) {
        return ResponseEntity.ok(gamificationService.getArtScore(userId));
    }

    /**
     * Get all post engagement tiers for the current user.
     * Shows per-post XP breakdown sorted by engagement (highest first).
     */
    @GetMapping("/posts")
    public ResponseEntity<List<PostTierResponse>> getMyPostTiers(
            @RequestHeader("X-User-ID") String userId) {
        return ResponseEntity.ok(gamificationService.getUserPostTiers(userId));
    }

    /**
     * Get all post engagement tiers for a specific user.
     */
    @GetMapping("/posts/{userId}")
    public ResponseEntity<List<PostTierResponse>> getUserPostTiers(
            @PathVariable String userId) {
        return ResponseEntity.ok(gamificationService.getUserPostTiers(userId));
    }

    /**
     * Get the top 10 artists leaderboard.
     */
    @GetMapping("/leaderboard")
    public ResponseEntity<List<LeaderboardEntry>> getLeaderboard() {
        return ResponseEntity.ok(gamificationService.getLeaderboard());
    }

}
