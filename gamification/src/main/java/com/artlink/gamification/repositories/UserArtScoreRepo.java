package com.artlink.gamification.repositories;

import com.artlink.gamification.models.UserArtScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserArtScoreRepo extends JpaRepository<UserArtScore, Long> {

    Optional<UserArtScore> findByUserId(String userId);

    List<UserArtScore> findTop10ByOrderByTotalXpDesc();

}
