package com.artlink.search.dto;

import lombok.Data;

import java.util.List;

@Data
public class UserResponseDto {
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
