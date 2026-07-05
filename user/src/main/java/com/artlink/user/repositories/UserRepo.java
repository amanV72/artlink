package com.artlink.user.repositories;


import com.artlink.user.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User,Long> {
    Optional<User> findByUsername(String username);
    List<User> findByKeycloakIdIn(List<String> id);
    Boolean existsByKeycloakId(String id);
    @Modifying
    @Query("""
    UPDATE User u
    SET u.stars = u.stars + 1
    WHERE u.keycloakId = :receiverId
    """)
    void incrementStars(@Param("receiverId") String receiverId);

    @Modifying
    @Query("""
    UPDATE User u
    SET u.stars = u.stars - 1
    WHERE u.keycloakId = :receiverId
      AND u.stars > 0
    """)
    void decrementStars(String receiverId);

    @Modifying
    @Query("""
    UPDATE User u
    SET u.followersCount = u.followersCount + 1
    WHERE u.keycloakId = :followingId
    """)
    int incrementFollowersCount(@Param("followingId") String followingId);

    @Modifying
    @Query("""
    UPDATE User u
    SET u.followingCount = u.followingCount + 1
    WHERE u.keycloakId = :followerId
    """)
    int incrementFollowingCount(@Param("followerId") String followerId);

    @Modifying
    @Query("""
    UPDATE User u
    SET u.followersCount = u.followersCount - 1
    WHERE u.keycloakId = :followingId
    AND u.followersCount > 0
    """)
    int decrementFollowersCount(@Param("followingId") String followingId);

    @Modifying
    @Query("""
    UPDATE User u
    SET u.followingCount = u.followingCount - 1
    WHERE u.keycloakId = :followerId
    AND u.followingCount > 0
    """)
    int decrementFollowingCount(@Param("followerId") String followerId);

}
