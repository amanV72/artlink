package com.artlink.user.services;

import com.artlink.user.dto.events.StarEvent;
import com.artlink.user.models.Stars;
import com.artlink.user.repositories.UserStarsRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserStarsService {
    private final UserStarsRepo starRepo;
    private final UserService userService;
    private final StreamBridge streamBridge;

    @Transactional
    public void giveStar(String giverId, String receiverId) {

        if(giverId.equals(receiverId)){
            throw new RuntimeException(
                    "Cannot star yourself"
            );
        }

        if(starRepo.existsByGiverIdAndReceiverId(
                giverId,
                receiverId
        )){
            return;
        }

        Stars star = new Stars();
        star.setGiverId(giverId);
        star.setReceiverId(receiverId);

        starRepo.save(star);

        userService.incrementStarCount(receiverId);

        // Publish star event to Kafka for Gamification Service
        streamBridge.send("starEvent-out-0", new StarEvent(giverId, receiverId, "STARRED"));
        log.info("User {} starred user {} → published star event", giverId, receiverId);
    }

    @Transactional
    public void removeStar(String giverId, String receiverId) {

        if(!starRepo.existsByGiverIdAndReceiverId(
                giverId,
                receiverId
        )){
            return;
        }

        starRepo.deleteByGiverIdAndReceiverId(
                giverId,
                receiverId
        );

        userService.decrementStarCount(receiverId);

        // Publish unstar event to Kafka for Gamification Service
        streamBridge.send("starEvent-out-0", new StarEvent(giverId, receiverId, "UNSTARRED"));
        log.info("User {} unstarred user {} → published unstar event", giverId, receiverId);
    }

    public boolean hasStarred(
            String giverId,
            String receiverId
    ) {
        return starRepo.existsByGiverIdAndReceiverId(
                giverId,
                receiverId
        );
    }

}
