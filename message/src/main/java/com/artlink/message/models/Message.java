package com.artlink.message.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;

@Entity
@Table(
        name = "messages",
        indexes = {
                @Index(
                        name = "idx_conversation_created",
                        columnList = "conversationId,createdAt"
                )
        }
)
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long conversationId;

    private String senderId;

    private String content;

    @Enumerated(EnumType.STRING)
    private MessageStatus status;

    @CreatedDate
    private Instant createdAt;

}
