package com.artlink.search.controllers;

import com.artlink.search.dto.PostSearchResponseDto;
import com.artlink.search.dto.UserResponseDto;
import com.artlink.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {
    private final SearchService searchService;

    @GetMapping("/suggestions")
    public ResponseEntity<List<UserResponseDto>> searchSuggestions(@RequestParam String q){
        log.info("Query from request is: {}", q);
        return ResponseEntity.ok(searchService.suggestUser(q));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDto>> perfectSearch(@RequestParam String q){
        return ResponseEntity.ok(searchService.searchUser(q));
    }

    @GetMapping("/posts")
    public ResponseEntity<List<PostSearchResponseDto>> searchPosts(@RequestParam String q){
        log.info("Post search query: {}", q);
        return ResponseEntity.ok(searchService.searchPosts(q));
    }

}
