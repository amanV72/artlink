package com.artlink.message.models;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;

@Entity
@Data
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private ConversationType type;

    // Null for DIRECT conversations
    private String name;

    private String directKey;

    private Long createdBy;

    @CreatedDate
    private Instant createdAt;
}
