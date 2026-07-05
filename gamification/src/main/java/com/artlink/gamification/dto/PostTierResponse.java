package com.artlink.gamification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostTierResponse {

    private String postId;
    private String currentTier;
    private int xpAwarded;

}
