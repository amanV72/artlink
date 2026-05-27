//package com.ecommerce.user.services;
//
//import org.springframework.stereotype.Service;
//
//@Service
//public class FollowService {
//}

package com.artlink.user.services;

import com.artlink.user.models.Follow;
import com.artlink.user.models.User;
import com.artlink.user.repositories.FollowRepo;
import com.artlink.user.repositories.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FollowService {

    private final FollowRepo followRepo;
    private final UserRepo userRepo;

    public String followUser(Long followerId, Long followingId) {

        if (followerId.equals(followingId)) {
            throw new RuntimeException("You cannot follow yourself");
        }

        User follower = userRepo.findById(followerId)
                .orElseThrow(() -> new RuntimeException("Follower user not found"));

        User following = userRepo.findById(followingId)
                .orElseThrow(() -> new RuntimeException("Following user not found"));

        boolean alreadyFollowing =
                followRepo.existsByFollowerIdAndFollowingId(
                        followerId,
                        followingId
                );

        if (alreadyFollowing) {
            throw new RuntimeException("Already following this user");
        }

        Follow follow = new Follow();

        follow.setFollowerId(followerId);
        follow.setFollowingId(followingId);
        follow.setCreatedAt(LocalDateTime.now());

        followRepo.save(follow);

        follower.setFollowingCount(
                followRepo.findByFollowerId(followerId).size()
        );

        following.setFollowersCount(
                followRepo.findByFollowingId(followingId).size()
        );

        userRepo.save(follower);
        userRepo.save(following);

        return "User followed successfully";
    }

    public String unfollowUser(Long followerId, Long followingId) {

        User follower = userRepo.findById(followerId)
                .orElseThrow(() -> new RuntimeException("Follower user not found"));

        User following = userRepo.findById(followingId)
                .orElseThrow(() -> new RuntimeException("Following user not found"));

        Follow follow = followRepo
                .findByFollowerIdAndFollowingId(
                        followerId,
                        followingId
                )
                .orElseThrow(() ->
                        new RuntimeException("Follow relation not found")
                );

        followRepo.delete(follow);

        follower.setFollowingCount(
                followRepo.findByFollowerId(followerId).size()
        );

        following.setFollowersCount(
                followRepo.findByFollowingId(followingId).size()
        );

        userRepo.save(follower);
        userRepo.save(following);

        return "User unfollowed successfully";
    }

    public List<Follow> getFollowers(Long userId) {

        userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return followRepo.findByFollowingId(userId);
    }

    public List<Follow> getFollowing(Long userId) {

        userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return followRepo.findByFollowerId(userId);
    }

    public boolean isFollowing(Long followerId, Long followingId) {

        return followRepo.existsByFollowerIdAndFollowingId(
                followerId,
                followingId
        );
    }
}
