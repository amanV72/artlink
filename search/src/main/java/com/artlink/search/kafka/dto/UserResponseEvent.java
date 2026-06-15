package com.artlink.search.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Data
@RequiredArgsConstructor

public class UserResponseEvent {
    private String id;
    private String username;

    private String fullName;

    private String bio;

    private String profilePicture;

    private String artCategory;

    private List<String> skills;

    private Boolean isVerified;

    private Integer followersCount;

    private Integer postsCount;

}
