package com.artlink.gamification.models;

/**
 * Engagement tiers for individual posts.
 * A post's XP is determined solely by which tier its total engagement
 * (likes + comments) falls into. This prevents spam — posts with < 5
 * engagement earn zero XP.
 */
public enum EngagementTier {

    UNNOTICED(0, 4, 0),
    SEEN(5, 19, 10),
    APPRECIATED(20, 49, 30),
    STANDOUT(50, 99, 75),
    HIT(100, 249, 150),
    VIRAL(250, 499, 300),
    MASTERPIECE(500, Integer.MAX_VALUE, 500);

    private final int minEngagement;
    private final int maxEngagement;
    private final int xp;

    EngagementTier(int minEngagement, int maxEngagement, int xp) {
        this.minEngagement = minEngagement;
        this.maxEngagement = maxEngagement;
        this.xp = xp;
    }

    public int getXp() {
        return xp;
    }

    public static EngagementTier fromEngagement(long totalEngagement) {
        for (EngagementTier tier : values()) {
            if (totalEngagement >= tier.minEngagement && totalEngagement <= tier.maxEngagement) {
                return tier;
            }
        }
        return UNNOTICED;
    }
}
