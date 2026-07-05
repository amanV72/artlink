package com.artlink.user.repositories;

import com.artlink.user.models.Stars;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserStarsRepo extends JpaRepository<Stars,Long> {
    boolean existsByGiverIdAndReceiverId(
            String giverId,
            String receiverId
    );
    void deleteByGiverIdAndReceiverId(
            String giverId,
            String receiverId
    );

    long countByReceiverId(String receiverId);

}
