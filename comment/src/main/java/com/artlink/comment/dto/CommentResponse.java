package com.artlink.comment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponse {

    private String id;
    private String postId;
    private String userId;
    private String content;
    private String parentId;
    private int replyCount;
    private boolean edited;
    private Instant createdAt;
    private Instant updatedAt;

}
