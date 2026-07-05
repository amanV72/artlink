package com.artlink.search.dto;

import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class PostSearchResponseDto {
    private String id;
    private String userId;
    private String caption;
    private List<String> tags;
    private long likeCount;
    private long commentCount;
    private Instant createdAt;
}
