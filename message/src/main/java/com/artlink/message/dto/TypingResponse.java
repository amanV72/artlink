package com.artlink.message.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TypingResponse {
    private Long conversationId;

    private String senderId;

    private boolean typing;
}
