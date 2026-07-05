package com.artlink.comment.repositories;

import com.artlink.comment.models.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepo extends MongoRepository<Comment, String> {

    Page<Comment> findByPostIdAndParentIdIsNullOrderByCreatedAtDesc(String postId, Pageable pageable);

    Page<Comment> findByParentIdOrderByCreatedAtAsc(String parentId, Pageable pageable);

    long countByPostId(String postId);

    long countByParentId(String parentId);

    List<Comment> findByParentId(String parentId);

    void deleteByParentId(String parentId);

}
