package com.artlink.like.repositories;

import com.artlink.like.models.PostLike;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PostLikeRepo extends JpaRepository<PostLike, Long> {

    boolean existsByUserIdAndPostId(String userId, String postId);

    @Modifying
    @Query("DELETE FROM PostLike pl WHERE pl.userId = :userId AND pl.postId = :postId")
    int deleteByUserIdAndPostId(String userId, String postId);

    long countByPostId(String postId);

    Page<PostLike> findByPostIdOrderByCreatedAtDesc(String postId, Pageable pageable);

    Page<PostLike> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

}
