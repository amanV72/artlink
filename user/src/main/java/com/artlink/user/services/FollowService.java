package com.artlink.user.services;

import com.artlink.user.models.Follow;
import com.artlink.user.repositories.FollowRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FollowService {
    private final FollowRepo followRepo;
    private final UserService userService;

   @Transactional
    public boolean followUser(String followerId, String followingId) {
       if (!userService.existsByKeycloakId(followingId)) {
           throw new RuntimeException("User not found");
       }
        if(followerId.equals(followingId)){
            throw new RuntimeException("Cannot follow yourself");
        }

        if(followRepo.existsByFollowerIdAndFollowingId(followerId,followingId)){
            return false;
        }

        Follow follow= new Follow();
        follow.setFollowerId(followerId);
        follow.setFollowingId(followingId);
        followRepo.save(follow);

        userService.incrementFollowerCount(followingId);
        userService.incrementFollowingCount(followerId);
        return true;
    }

    @Transactional
    public boolean unfollowUser(String followerId, String followingId) {

        if(!followRepo.existsByFollowerIdAndFollowingId(
                followerId,
                followingId
        )){
            return false;
        }

        followRepo.deleteByFollowerIdAndFollowingId(
                followerId,
                followingId
        );

        userService.decrementFollowerCount(followingId);
        userService.decrementFollowingCount(followerId);

        return true;

    }
}
