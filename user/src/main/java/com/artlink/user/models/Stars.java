package com.artlink.user.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;

@Entity
@Table(
        name = "user_stars",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "giver_id",
                                "receiver_id"
                        }
                )
        }
)
@Data
@NoArgsConstructor
public class Stars {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String giverId;

    private String receiverId;

    @CreatedDate
    private Instant createdAt;
}
