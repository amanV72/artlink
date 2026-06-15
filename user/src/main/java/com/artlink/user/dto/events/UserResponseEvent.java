package com.artlink.user.dto.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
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

    public UserResponseEvent(String username, String fullName) {
        this.username=username;
        this.fullName=fullName;

    }
}
