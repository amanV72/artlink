package com.artlink.gamification.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Tracks per-post engagement tier and XP awarded.
 * Only stores gamification-specific data — engagement counts
 * are NOT duplicated here since they come from the Post Service
 * via Kafka events on every update.
 */
@Data
@Entity
@Table(name = "post_engagements",
        uniqueConstraints = @UniqueConstraint(columnNames = "postId"))
@NoArgsConstructor
@AllArgsConstructor
public class PostEngagement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String postId;

    @Column(nullable = false)
    private String authorUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EngagementTier currentTier;

    private int xpAwarded;

    private Instant lastUpdated;

}
