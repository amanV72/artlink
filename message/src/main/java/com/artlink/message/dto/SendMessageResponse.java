package com.artlink.message.dto;

import com.artlink.message.models.MessageStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendMessageResponse {
    private Long id;

    private Long conversationId;

    private String senderId;

    private String content;

    private MessageStatus status;

    private Instant createdAt;
}
