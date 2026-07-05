package com.artlink.search.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.time.Instant;
import java.util.List;

@Document(indexName = "posts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostDocument {

    @Id
    private String id; // MongoDB ObjectId — guarantees upsert, no duplicates

    private String userId;

    private String caption;

    private List<String> tags;

    private long likeCount;

    private long commentCount;

    private Instant createdAt;

}
