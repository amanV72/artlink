package com.artlink.search.service;

import com.artlink.search.dto.PostSearchResponseDto;
import com.artlink.search.dto.UserResponseDto;
import com.artlink.search.kafka.dto.PostResponseEvent;
import com.artlink.search.kafka.dto.UserResponseEvent;
import com.artlink.search.models.PostDocument;
import com.artlink.search.models.UserDocument;
import com.artlink.search.repositories.PostSearchRepo;
import com.artlink.search.repositories.UserSearchRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {
    private final UserSearchRepo userSearchRepo;
    private final PostSearchRepo postSearchRepo;
    private final ElasticsearchOperations operations;

    // ==================== USER INDEXING ====================

    public void addUser(UserResponseEvent event){
        UserDocument document= new UserDocument();

        document.setId(event.getId());
        document.setUsername(event.getUsername());
        document.setBio(event.getBio());
        document.setFullName(event.getFullName());
        document.setProfilePicture(event.getProfilePicture());
        document.setArtCategory(event.getArtCategory());
        document.setSkills(event.getSkills());
        document.setIsVerified(event.getIsVerified());
        document.setFollowersCount(event.getFollowersCount());
        document.setPostsCount(event.getPostsCount());

        userSearchRepo.save(document);
        log.info("Indexed user {} in Elasticsearch (upsert)", event.getId());
    }

    // ==================== POST INDEXING ====================

    public void addOrUpdatePost(PostResponseEvent event){
        PostDocument document = new PostDocument();

        document.setId(event.getId());         // MongoDB ObjectId → ES doc ID → guarantees upsert
        document.setUserId(event.getUserId());
        document.setCaption(event.getCaption());
        document.setTags(event.getTags());
        document.setLikeCount(event.getLikeCount());
        document.setCommentCount(event.getCommentCount());
        document.setCreatedAt(event.getCreatedAt());

        postSearchRepo.save(document);
        log.info("Indexed post {} in Elasticsearch (upsert)", event.getId());
    }

    // ==================== USER SEARCH ====================

    public  List<UserResponseDto> suggestUser(String q) {
        Query query= NativeQuery.builder()
                .withQuery(x->x.multiMatch(m->m.query(q)
                        .fields(
                                "username.autocomplete",
                                "fullName.autocomplete"
                        )

                )).build();
        log.info("Query after build is:{}",query);
        return operations.search(query, UserDocument.class)
                .stream()
                .map(docs->{
                    UserResponseDto dto= new UserResponseDto();
                    dto.setId(docs.getContent().getId());
                    dto.setUsername(docs.getContent().getUsername());
                    dto.setFullName(docs.getContent().getFullName());
                    dto.setBio(docs.getContent().getBio());
                    dto.setProfilePicture(docs.getContent().getProfilePicture());
                    dto.setArtCategory(docs.getContent().getArtCategory());
                    dto.setSkills(docs.getContent().getSkills());
                    dto.setIsVerified(docs.getContent().getIsVerified());
                    dto.setFollowersCount(docs.getContent().getFollowersCount());
                    dto.setPostsCount(docs.getContent().getPostsCount());
                    return dto;
                })
                .toList();
    }

    public List<UserResponseDto> searchUser(String q){
        Query query= NativeQuery.builder()
                .withQuery(x->x.multiMatch(m->m.query(q)
                        .fields(
                                "username",
                                "fullName",
                                "bio",
                                "skills",
                                "artCategory"
                        )

                )).build();

        return operations.search(query, UserDocument.class)
                .stream().map(docs->{
                    UserResponseDto dto= new UserResponseDto();
                    dto.setId(docs.getContent().getId());
                    dto.setUsername(docs.getContent().getUsername());
                    dto.setFullName(docs.getContent().getFullName());
                    dto.setBio(docs.getContent().getBio());
                    dto.setProfilePicture(docs.getContent().getProfilePicture());
                    dto.setArtCategory(docs.getContent().getArtCategory());
                    dto.setSkills(docs.getContent().getSkills());
                    dto.setIsVerified(docs.getContent().getIsVerified());
                    dto.setFollowersCount(docs.getContent().getFollowersCount());
                    dto.setPostsCount(docs.getContent().getPostsCount());
                    return dto;
                }).toList();
    }

    // ==================== POST SEARCH ====================

    public List<PostSearchResponseDto> searchPosts(String q){
        Query query = NativeQuery.builder()
                .withQuery(x -> x.multiMatch(m -> m.query(q)
                        .fields(
                                "caption",
                                "tags"
                        )
                )).build();

        return operations.search(query, PostDocument.class)
                .stream().map(docs -> {
                    PostSearchResponseDto dto = new PostSearchResponseDto();
                    dto.setId(docs.getContent().getId());
                    dto.setUserId(docs.getContent().getUserId());
                    dto.setCaption(docs.getContent().getCaption());
                    dto.setTags(docs.getContent().getTags());
                    dto.setLikeCount(docs.getContent().getLikeCount());
                    dto.setCommentCount(docs.getContent().getCommentCount());
                    dto.setCreatedAt(docs.getContent().getCreatedAt());
                    return dto;
                }).toList();
    }
}
