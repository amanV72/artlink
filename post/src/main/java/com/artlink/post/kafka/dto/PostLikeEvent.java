package com.artlink.post.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostLikeEvent {
    private String postId;
    private String action; // LIKED or UNLIKED
}
