package com.artlink.gamification.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostResponseEvent {
    private String id;
    private String userId;
    private String caption;
    private List<String> tags;
    private long likeCount;
    private long commentCount;
    private Instant createdAt;
}
