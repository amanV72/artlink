package com.artlink.gamification.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StarEvent {
    private String giverId;
    private String receiverId;
    private String action; // STARRED or UNSTARRED
}
