package com.artlink.user.controllers;

import com.artlink.user.services.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class FollowController {
    private final FollowService followService;

    @PostMapping("/{followingId}/follow")
    public ResponseEntity<String> follow(@RequestHeader("X-User-ID") String followerId,
                                           @PathVariable String followingId){
       boolean isFollow= followService.followUser(followerId,followingId);

       if(isFollow)
        return ResponseEntity.ok().build();
       else
           return ResponseEntity.notFound().build();
    }

    @PostMapping("/{followingId}/unfollow")
    public ResponseEntity<Void> unfollow(@RequestHeader("X-User-ID") String followerId,
                                       @PathVariable String followingId){
        boolean isUnFollow=followService.unfollowUser(followerId,followingId);
        if(isUnFollow)
            return ResponseEntity.ok().build();
        else
            return ResponseEntity.notFound().build();
    }
}
