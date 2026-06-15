package com.artlink.search.service;

import com.artlink.search.dto.UserResponseDto;
import com.artlink.search.kafka.dto.UserResponseEvent;
import com.artlink.search.models.UserDocument;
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
    private final ElasticsearchOperations operations;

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
    }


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
}
