package com.artlink.gamification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArtScoreResponse {

    private String userId;
    private long postXp;
    private long starXp;
    private long totalXp;
    private int level;
    private String title;
    private long xpToNextLevel;

}
