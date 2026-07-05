package com.artlink.gamification.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Tracks a user's total ArtScore (XP) and derived level.
 * XP comes from two sources only:
 *   1. Post tier XP — sum of all their posts' tier XPs
 *   2. Star XP — 15 XP per star received on their profile
 */
@Data
@Entity
@Table(name = "user_artscores",
        uniqueConstraints = @UniqueConstraint(columnNames = "userId"))
@NoArgsConstructor
@AllArgsConstructor
public class UserArtScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String userId;

    private long postXp;

    private long starXp;

    private long totalXp;

    private int level;

    @Column(length = 20)
    private String title;

    private Instant updatedAt;

    /**
     * Recalculate totalXp and derive level + title.
     */
    public void recalculate() {
        this.totalXp = this.postXp + this.starXp;
        this.level = calculateLevel(this.totalXp);
        this.title = titleForLevel(this.level);
        this.updatedAt = Instant.now();
    }

    public static int calculateLevel(long totalXp) {
        if (totalXp >= 100_000) return 8;
        if (totalXp >= 50_000) return 7;
        if (totalXp >= 20_000) return 6;
        if (totalXp >= 8_000) return 5;
        if (totalXp >= 3_000) return 4;
        if (totalXp >= 1_000) return 3;
        if (totalXp >= 200) return 2;
        return 1;
    }

    public static String titleForLevel(int level) {
        return switch (level) {
            case 1 -> "Spark";
            case 2 -> "Rising";
            case 3 -> "Creator";
            case 4 -> "Artisan";
            case 5 -> "Prodigy";
            case 6 -> "Virtuoso";
            case 7 -> "Luminary";
            case 8 -> "Icon";
            default -> "Spark";
        };
    }
}
