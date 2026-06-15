package com.artlink.search.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Generated;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.util.List;

@Document(indexName = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDocument {

    @Id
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
