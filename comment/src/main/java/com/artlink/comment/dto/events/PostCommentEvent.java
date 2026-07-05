package com.artlink.comment.dto.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostCommentEvent {
    private String postId;
    private int delta; // +1 for added, -N for deleted (includes cascaded replies)
}
