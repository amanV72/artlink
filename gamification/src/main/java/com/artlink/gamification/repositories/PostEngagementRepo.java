package com.artlink.gamification.repositories;

import com.artlink.gamification.models.PostEngagement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostEngagementRepo extends JpaRepository<PostEngagement, Long> {

    Optional<PostEngagement> findByPostId(String postId);

    List<PostEngagement> findByAuthorUserIdOrderByXpAwardedDesc(String authorUserId);

}
