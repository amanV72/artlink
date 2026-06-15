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
public class GetMessageResponse {
    private Long id;

    private String senderId;

    private String content;

    private MessageStatus status;

    private Instant createdAt;
}
